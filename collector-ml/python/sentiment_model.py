import torch
from transformers import AutoTokenizer, AutoModelForSequenceClassification, pipeline
from deep_translator import GoogleTranslator

def load_sentiment_model(model_name="cardiffnlp/twitter-roberta-base-sentiment"):
    """
    Load pretrained sentiment analysis model (Twitter-RoBERTa) and tokenizer.
    Also creates a Vietnamese->English translator using deep_translator.
    
    Returns:
        classifier: Hugging Face pipeline (sentiment analysis)
        translator: googletrans Translator object
        tokenizer: Tokenizer for sentiment model
        model: Sentiment model
        label_to_emotion: dict mapping label -> readable emotion
    """
    device = 0 if torch.cuda.is_available() else -1

    # Load tokenizer + model
    tokenizer = AutoTokenizer.from_pretrained(model_name)
    model = AutoModelForSequenceClassification.from_pretrained(
        model_name,
        use_safetensors=True
    )

    if device == 0:
        model = model.cuda()

    # Sentiment analysis pipeline
    classifier = pipeline(
        "sentiment-analysis",
        model=model,
        tokenizer=tokenizer,
        device=device
    )

    # Vietnamese -> English translator (using deep_translator)
    translator = GoogleTranslator(source='vi', target='en')

    # Mapping label -> readable emotion
    label_to_emotion = {
        "LABEL_0": "Negative",
        "LABEL_1": "Neutral",
        "LABEL_2": "Positive"
    }

    return classifier, translator, tokenizer, model, label_to_emotion
