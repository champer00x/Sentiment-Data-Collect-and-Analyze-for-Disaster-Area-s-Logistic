#!/usr/bin/env python3
"""
Configuration settings for the Python ML models.
Centralized location for all configurable parameters.
"""

# ==================== Model Settings ====================

# Sentiment Analysis Model
SENTIMENT_MODEL_NAME = "cardiffnlp/twitter-roberta-base-sentiment"

# Category Embedding Model
CATEGORY_EMBED_MODEL = "intfloat/multilingual-e5-base"

# Default category configuration file
DEFAULT_CATEGORY_FILE = "categories.json"

# ==================== Processing Settings ====================

# Default batch size for processing
DEFAULT_BATCH_SIZE = 16

# Category classification threshold
CATEGORY_THRESHOLD = 0.87

# Maximum number of categories to return per text
MAX_CATEGORIES = 2

# ==================== Text Processing ====================

# Maximum words to process for sentiment analysis
MAX_SENTIMENT_WORDS = 250

# Vietnamese character set for language detection
VIETNAMESE_CHARS = "àáảãạăắằẳẵặâấầẩẫậèéẻẽẹêếềểễệìíỉĩịòóỏõọôốồổỗộơớờởỡợùúủũụưứừửữựỳýỷỹỵđ"

# ==================== Sentiment Labels ====================

SENTIMENT_LABEL_MAP = {
    "LABEL_0": "Negative",
    "LABEL_1": "Neutral",
    "LABEL_2": "Positive"
}

SENTIMENT_UNKNOWN = "Unknown"

# ==================== Hybrid Scoring Weights ====================

# Weight for max similarity in hybrid scoring
HYBRID_MAX_WEIGHT = 0.35

# Weight for mean similarity in hybrid scoring
HYBRID_MEAN_WEIGHT = 0.65

# Contrast power for score normalization
CONTRAST_POWER = 2.5
