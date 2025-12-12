# category_model.py
import json
import torch
import os
from sentence_transformers import SentenceTransformer, util

def load_category_model(
    category_file="categories.json",
    embed_model_name="intfloat/multilingual-e5-base",
):
    """
    Load category classification model using multilingual embeddings.
    
    Args:
        category_file: JSON file mapping category -> list of sample phrases
        embed_model_name: SentenceTransformer model name
    
    Returns:
        embed_model: embedding model
        categories: dict, raw category dictionary
        category_embeddings: dict with 'individual' and 'mean' embeddings for each category
    """
    
    # Auto-resolve path if only filename is provided
    if not os.path.isabs(category_file):
        # First, try finding it in the same directory as this script (Model folder)
        script_dir = os.path.dirname(os.path.abspath(__file__))
        potential_path = os.path.join(script_dir, category_file)
        
        if os.path.exists(potential_path):
            category_file = potential_path
        elif not os.path.exists(category_file):
            # If file doesn't exist in current directory either, raise error
            raise FileNotFoundError(
                f"Cannot find '{category_file}'. "
                f"Searched in current directory and {script_dir}"
            )
    
    # Load category dictionary
    with open(category_file, "r", encoding="utf-8") as f:
        categories = json.load(f)

    # Load embedding model
    embed_model = SentenceTransformer(embed_model_name)

    # Precompute embeddings for all keywords to speed up classification
    category_embeddings = {}
    for cat, examples in categories.items():
        vecs = embed_model.encode(
            examples, 
            normalize_embeddings=True, 
            convert_to_tensor=True
        )
        # Store both individual embeddings and mean embedding
        mean_vec = vecs.mean(dim=0, keepdim=True)
        mean_vec = mean_vec / mean_vec.norm()  # Re-normalize
        
        category_embeddings[cat] = {
            'individual': vecs,
            'mean': mean_vec
        }

    return embed_model, categories, category_embeddings


def classify_category_relevant(text, embed_model, category_embeddings, threshold=0.5, top_k=3, use_hybrid=True, use_contrast=True):
    """
    Classify text into relevant categories using optimized scoring.
    
    Args:
        text: string
        embed_model: SentenceTransformer
        category_embeddings: dict with 'individual' and 'mean' embeddings
        threshold: float, min similarity to be considered relevant (0.0-1.0)
        top_k: int or None, max number of labels to return
        use_hybrid: bool, if True use hybrid score (mean + max), else use max only
        use_contrast: bool, apply contrast normalization to increase score separation
    
    Returns:
        list of tuples (category, score) sorted by score descending
    """
    text_vec = embed_model.encode(
        text,
        normalize_embeddings=True,
        convert_to_tensor=True
    )

    raw_scores = []

    for cat, emb_dict in category_embeddings.items():
        # Max similarity with individual examples
        max_sim = util.cos_sim(text_vec, emb_dict['individual'])[0].max().item()
        
        if use_hybrid:
            # Mean similarity with category centroid
            mean_sim = util.cos_sim(text_vec, emb_dict['mean'])[0].item()
            # Optimized hybrid: prioritize mean for broader context
            hybrid_score = 0.35 * max_sim + 0.65 * mean_sim
        else:
            hybrid_score = max_sim
            
        raw_scores.append((cat, hybrid_score))
    
    # Apply contrast normalization to increase separation
    if use_contrast and raw_scores:
        scores_only = [s for _, s in raw_scores]
        min_score = min(scores_only)
        max_score = max(scores_only)
        score_range = max_score - min_score
        
        if score_range > 0:
            # Stretch scores using power function to increase contrast
            normalized_scores = []
            for cat, score in raw_scores:
                # Normalize to 0-1 range
                norm_score = (score - min_score) / score_range
                # Apply power function to increase contrast (power=2.5)
                contrast_score = norm_score ** 2.5
                # Scale back to original range
                final_score = min_score + contrast_score * score_range
                normalized_scores.append((cat, final_score))
            raw_scores = normalized_scores
    
    # Filter by threshold
    labels = [(cat, score) for cat, score in raw_scores if score >= threshold]

    # Sort by similarity descending
    labels.sort(key=lambda x: x[1], reverse=True)

    if top_k:
        labels = labels[:top_k]

    return labels


def batch_classify_category_relevant(text_list, embed_model, category_embeddings, threshold=0.5, top_k=3, use_hybrid=True, use_contrast=True, batch_size=32):
    """
    Batch classify multiple texts efficiently with optimized scoring.
    
    Args:
        text_list: list of strings
        embed_model: SentenceTransformer
        category_embeddings: dict
        threshold: float, similarity threshold
        top_k: int or None, max labels per text
        use_hybrid: bool, use hybrid scoring
        use_contrast: bool, apply contrast normalization
        batch_size: int, batch size for encoding (optimize GPU usage)
    
    Returns:
        list of lists, each containing (category, score) tuples
    """
    # Batch encode all texts at once for better performance
    text_vecs = embed_model.encode(
        text_list,
        normalize_embeddings=True,
        convert_to_tensor=True,
        batch_size=batch_size,
        show_progress_bar=False
    )
    
    results = []
    for text_vec in text_vecs:
        raw_scores = []
        for cat, emb_dict in category_embeddings.items():
            max_sim = util.cos_sim(text_vec, emb_dict['individual'])[0].max().item()
            
            if use_hybrid:
                mean_sim = util.cos_sim(text_vec, emb_dict['mean'])[0].item()
                hybrid_score = 0.35 * max_sim + 0.65 * mean_sim
            else:
                hybrid_score = max_sim
                
            raw_scores.append((cat, hybrid_score))
        
        # Apply contrast normalization
        if use_contrast and raw_scores:
            scores_only = [s for _, s in raw_scores]
            min_score = min(scores_only)
            max_score = max(scores_only)
            score_range = max_score - min_score
            
            if score_range > 0:
                normalized_scores = []
                for cat, score in raw_scores:
                    norm_score = (score - min_score) / score_range
                    contrast_score = norm_score ** 2.5
                    final_score = min_score + contrast_score * score_range
                    normalized_scores.append((cat, final_score))
                raw_scores = normalized_scores
        
        # Filter and sort
        labels = [(cat, score) for cat, score in raw_scores if score >= threshold]
        labels.sort(key=lambda x: x[1], reverse=True)
        if top_k:
            labels = labels[:top_k]
        results.append(labels)
    
    return results


# Optional: Single-label backward compatibility
def classify_category(text, embed_model, category_embeddings):
    """
    Single-label classification (returns the best category only)
    """
    labels = classify_category_relevant(text, embed_model, category_embeddings, threshold=0.0, top_k=1)
    return labels[0] if labels else (None, 0.0)
