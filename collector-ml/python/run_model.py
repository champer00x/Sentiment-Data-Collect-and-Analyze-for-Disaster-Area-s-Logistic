#!/usr/bin/env python3
"""
Runner script cho Sentiment & Category Analysis Model
Sử dụng: python run_model.py <input_csv> <output_csv> [text_column]
"""
import sys
import os
import traceback
import argparse
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
sys.stderr.reconfigure(encoding='utf-8', errors='replace')



def main():
    parser = argparse.ArgumentParser(description='Sentiment & Category Analysis')
    parser.add_argument('input_csv', help='Path to input CSV file')
    parser.add_argument('output_csv', help='Path to output CSV file')
    parser.add_argument('--text-column', default='cleaned_body', 
                        help='Column name containing text to analyze (default: cleaned_body)')
    parser.add_argument('--category-file', default='python/categories.json',
                        help='Path to categories.json file')
    
    args = parser.parse_args()
    
    try:
        from model import SentimentCategoryModel
        
        # Initialize model
        model = SentimentCategoryModel(
            category_file=args.category_file
        )
        
        # Process CSV
        model.process_csv(
            input_csv=args.input_csv,
            output_csv=args.output_csv,
            text_column=args.text_column
        )
        
        print('\n✅ Analysis complete!')
        sys.exit(0)
        
    except ImportError as e:
        print(f'\n❌ ERROR: Missing Python package: {e}')
        print('\nInstall: pip install torch transformers sentence-transformers deep-translator pandas')
        sys.exit(1)
        
    except FileNotFoundError as e:
        print(f'\n❌ ERROR: File not found: {e}')
        sys.exit(1)
        
    except KeyError as e:
        print(f'\n❌ ERROR: Column not found in CSV: {e}')
        print('Please check available columns in your CSV file.')
        sys.exit(1)
        
    except Exception as e:
        print(f'\n❌ ERROR: {type(e).__name__}: {e}')
        traceback.print_exc()
        sys.exit(1)


if __name__ == '__main__':
    main()
