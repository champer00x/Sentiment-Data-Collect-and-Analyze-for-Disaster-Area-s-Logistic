#!/usr/bin/env python3
"""
Utility functions for the ML pipeline.
"""
import os
from typing import Optional


def find_project_root() -> str:
    """
    Find the project root directory by looking for marker files.
    """
    current = os.path.dirname(os.path.abspath(__file__))
    
    while current != os.path.dirname(current):  # Not at filesystem root
        if os.path.exists(os.path.join(current, "pom.xml")) and \
           os.path.exists(os.path.join(current, "python")):
            return current
        current = os.path.dirname(current)
    
    return os.getcwd()


def resolve_path(filename: str, search_dirs: Optional[list] = None) -> str:
    """
    Resolve a filename to its full path by searching in multiple directories.
    
    Args:
        filename: The file to find
        search_dirs: Optional list of directories to search
    
    Returns:
        Full path to the file
    
    Raises:
        FileNotFoundError: If file cannot be found
    """
    if os.path.isabs(filename) and os.path.exists(filename):
        return filename
    
    # Default search directories
    if search_dirs is None:
        script_dir = os.path.dirname(os.path.abspath(__file__))
        project_root = find_project_root()
        search_dirs = [
            os.getcwd(),
            script_dir,
            os.path.join(project_root, "python"),
            project_root
        ]
    
    for directory in search_dirs:
        full_path = os.path.join(directory, filename)
        if os.path.exists(full_path):
            return full_path
    
    raise FileNotFoundError(
        f"Cannot find '{filename}'. Searched in: {', '.join(search_dirs)}"
    )


def is_vietnamese(text: str) -> bool:
    """
    Check if text contains Vietnamese characters.
    """
    from config import VIETNAMESE_CHARS
    return any(c in VIETNAMESE_CHARS for c in text.lower())


def truncate_text(text: str, max_words: int) -> str:
    """
    Truncate text to a maximum number of words.
    """
    if not text:
        return ""
    words = text.split()
    if len(words) <= max_words:
        return text
    return ' '.join(words[:max_words])


def safe_translate(translator, text: str, cache: dict) -> str:
    """
    Safely translate text with caching.
    
    Args:
        translator: GoogleTranslator instance
        text: Text to translate
        cache: Translation cache dictionary
    
    Returns:
        Translated text (or original if translation fails)
    """
    if not text:
        return ""
    
    if text in cache:
        return cache[text]
    
    try:
        translated = translator.translate(text)
        cache[text] = translated
        return translated
    except Exception:
        cache[text] = text
        return text
