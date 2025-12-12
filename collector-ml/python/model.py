#!/usr/bin/env python3
"""
Model đơn giản: Đọc CSV -> Phân tích Sentiment & Category -> Xuất CSV với cột kết quả
"""
import os
import pandas as pd
from category_model import load_category_model, batch_classify_category_relevant
from sentiment_model import load_sentiment_model


class SentimentCategoryModel:
    def __init__(
        self, 
        category_file="categories.json",
        category_threshold=0.87
    ):
        """Khởi tạo models"""
        print("🔄 Đang tải category model...")
        self.category_embed_model, self.categories, self.category_embeddings = load_category_model(
            category_file=category_file,
            embed_model_name="intfloat/multilingual-e5-base"
        )
        
        print("🔄 Đang tải sentiment model...")
        (
            self.sentiment_classifier,
            self.translator,
            self.sentiment_tokenizer,
            self.sentiment_model,
            self.sentiment_label_map
        ) = load_sentiment_model(model_name="cardiffnlp/twitter-roberta-base-sentiment")
        
        self.category_threshold = category_threshold
        self.translation_cache: dict[str, str] = {}
        
        print(f"✅ Models đã sẵn sàng!\n")
    
    def _is_vietnamese(self, text):
        """Kiểm tra text có chứa ký tự tiếng Việt"""
        vietnamese_chars = "àáảãạăắằẳẵặâấầẩẫậèéẻẽẹêếềểễệìíỉĩịòóỏõọôốồổỗộơớờởỡợùúủũụưứừửữựỳýỷỹỵđ"
        return any(c in vietnamese_chars for c in text.lower())
    
    def process_csv(self, input_csv, output_csv, text_column='cleaned_body', batch_size=16):
        """
        Đọc CSV, phân tích, và xuất CSV với cột kết quả
        
        Args:
            input_csv: Đường dẫn file CSV đầu vào
            output_csv: Đường dẫn file CSV đầu ra
            text_column: Tên cột chứa text cần phân tích (mặc định: 'cleaned_body')
            batch_size: Số lượng texts xử lý cùng lúc
        
        Returns:
            DataFrame với 2 cột mới: 'sentiment' và 'category'
        """
        print(f"📖 Đọc file: {input_csv}")
        df = pd.read_csv(input_csv, header=None, names=["cleaned_body"])

        
        # Auto-detect text column if not exists
        if text_column not in df.columns:
            print(f"⚠️  Không tìm thấy cột '{text_column}'")
            print(f"📋 Các cột hiện có: {', '.join(df.columns.tolist())}")
            
            # Tìm cột text đầu tiên (cột có type object/string)
            text_cols = df.select_dtypes(include=['object']).columns.tolist()
            if text_cols:
                text_column = text_cols[0]
                print(f"✅ Tự động chọn cột: '{text_column}'")
            else:
                raise ValueError(f"Không tìm thấy cột text nào! Các cột: {df.columns.tolist()}")
        
        print(f"✅ Đã đọc {len(df)} dòng")
        
        # Lọc dòng hợp lệ (có text)
        valid_mask = df[text_column].notna() & (df[text_column].str.strip() != "")
        valid_df = df[valid_mask].copy()
        invalid_count = len(df) - len(valid_df)
        
        if invalid_count > 0:
            print(f"⚠️  Bỏ qua {invalid_count} dòng không có text")
        
        # Xử lý theo batch
        print(f"\nĐang phân tích {len(valid_df)} texts...")
        
        all_sentiments = []
        all_categories = []
        
        texts = valid_df[text_column].tolist()
        
        for i in range(0, len(texts), batch_size):
            batch_texts = texts[i:i+batch_size]
            
            # 1. Phân loại category (batch)
            category_results_batch = batch_classify_category_relevant(
                batch_texts,
                self.category_embed_model,
                self.category_embeddings,
                threshold=self.category_threshold,
                top_k=2,
                use_hybrid=True,
                use_contrast=True
            )
            
            # 2. Phân tích sentiment cho từng text
            for text, category_results in zip(batch_texts, category_results_batch):
                # Lưu category
                if category_results:
                    categories = ", ".join([cat for cat, score in category_results])
                else:
                    categories = ""
                all_categories.append(categories)
                
                text_for_sentiment = self._prepare_sentiment_text(text)
                if not text_for_sentiment:
                    all_sentiments.append("Unknown")
                    continue
                
                # Phân tích sentiment
                sentiment_result = self.sentiment_classifier(text_for_sentiment)[0]
                sentiment_label = self.sentiment_label_map[sentiment_result["label"]]
                all_sentiments.append(sentiment_label)
            
            # Hiển thị tiến độ
            processed = min(i + batch_size, len(texts))
            percentage = processed * 100 // len(texts)
            print(f"PROGRESS:{percentage}:{processed}/{len(texts)}")
            print(f"  Processed: {processed}/{len(texts)} ({percentage}%)")
        
        # Thêm cột kết quả vào DataFrame
        df['sentiment'] = None
        df['category'] = None
        
        df.loc[valid_mask, 'sentiment'] = all_sentiments
        df.loc[valid_mask, 'category'] = all_categories
        
        # Clean text fields - remove newlines để CSV đọc được
        for col in df.columns:
            if df[col].dtype == 'object':
                df[col] = df[col].apply(lambda x: x.replace('\n', ' ').replace('\r', ' ') if isinstance(x, str) else x)
        
        # Lưu file CSV (cleaned)
        print(f"\n💾 Lưu kết quả: {output_csv}")
        df.to_csv(output_csv, index=False, encoding='utf-8')
        
        # Lưu thêm file Excel
        excel_output = output_csv.rsplit('.', 1)[0] + '.xlsx'
        print(f"💾 Lưu Excel: {excel_output}")
        try:
            df.to_excel(excel_output, index=False, engine='openpyxl')
            print(f"✅ Đã tạo file Excel!")
        except ImportError:
            print("⚠️  Cần cài openpyxl để xuất Excel: pip install openpyxl")
        except Exception as e:
            print(f"⚠️  Không thể tạo Excel: {e}")
        
        print(f"✅ Hoàn thành! Đã xử lý {len(valid_df)}/{len(df)} dòng\n")
        
        # Hiển thị thống kê
        print("📊 Phân bố Sentiment:")
        sentiment_counts = df['sentiment'].value_counts()
        for sentiment, count in sentiment_counts.items():
            percentage = count * 100 / len(valid_df)
            print(f"  {sentiment:12s}: {count:4d} ({percentage:5.1f}%)")
        
        print("\nTop 5 Categories:")
        category_counts = {}
        for cats in df['category'].dropna():
            for cat in cats.split(','):
                cat = cat.strip()
                if cat:
                    category_counts[cat] = category_counts.get(cat, 0) + 1
        
        for cat, count in sorted(category_counts.items(), key=lambda x: x[1], reverse=True)[:5]:
            print(f"  {cat:20s}: {count:4d}")
        
        return df

    def _prepare_sentiment_text(self, raw_text: str) -> str:
        if not raw_text:
            return ""
        limited = ' '.join(raw_text.split()[:250])
        if not limited:
            return ""
        if not self._is_vietnamese(limited):
            return limited
        if limited in self.translation_cache:
            return self.translation_cache[limited]
        try:
            translated = self.translator.translate(limited)
        except Exception:
            translated = limited
        self.translation_cache[limited] = translated
        return translated


def process_csv_file(input_csv, output_csv=None, category_file="categories.json"):
    """
    Hàm tiện lợi để xử lý CSV
    
    Args:
        input_csv: File CSV đầu vào
        output_csv: File CSV đầu ra (tự động tạo nếu None)
        category_file: File JSON chứa categories
    
    Returns:
        Đường dẫn file output
    """
    # Tự động tạo tên file output
    if output_csv is None:
        base_name = os.path.splitext(input_csv)[0]
        output_csv = f"{base_name}_analyzed.csv"
    
    # Tạo model và xử lý
    model = SentimentCategoryModel(category_file=category_file)
    model.process_csv(input_csv, output_csv)
    
    return output_csv



