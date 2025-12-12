# Sentiment & Category Analysis (JavaFX + Python)

This project combines a JavaFX desktop UI with a Python NLP pipeline to analyze CSV data, classify sentiments, and group related categories. The Java side provides an interactive workflow (file pickers, charts, filtering, and progress tracking) while Python handles the heavy ML processing (sentence-transformer embeddings + RoBERTa sentiment).

## Features

- Cross-platform launcher script (`run.sh`) that builds and starts the JavaFX UI via Maven.
- Interactive UI with:
  - File pickers for input/output CSVs.
  - Live progress indicator with percentage + detail text.
  - Stop button to cancel a long-running analysis.
  - Results tab (filter by date, summary KPI cards, wrapped columns).
  - Multiple charts (pie, bar, and time-series) rendered within a single container.
  - Input file preview showing first 15 lines.
- Python pipeline:
  - Auto-detects text column if `cleaned_body` is missing.
  - Uses `sentence-transformers` for category matching and RoBERTa for sentiment.
  - Optional translation (cached) for Vietnamese text to improve sentiment accuracy.

## Requirements

- JDK 17+
- Maven 3.8+
- Python 3.10 (recommended) with the following packages:
  - `torch`
  - `transformers`
  - `sentence-transformers`
  - `deep-translator`
  - `pandas`

The repository is set up to use a local virtual environment at `.venv` automatically when launching the app.

## Initial Setup

```bash
cd "/Users/user1/Desktop/Project OOp"  # adjust if you cloned elsewhere

# 1. Create and activate the virtual environment
python3 -m venv .venv
source .venv/bin/activate  # Windows PowerShell: .venv\Scripts\Activate.ps1

# 2. Install Python dependencies inside the venv
pip install torch transformers sentence-transformers deep-translator pandas

# 3. (Optional) Pin numpy < 2 to avoid ABI issues with older PyTorch wheels
pip install "numpy<2"

# 4. Deactivate venv when done (JavaFX launcher will still use it automatically)
deactivate
```

## Running the Application

### With the helper script (recommended)

```bash
# From the project root
./run.sh
```

The script switches to the repo directory, verifies `mvn` is available, and launches `mvn clean javafx:run`.

### Manually via Maven

```bash
mvn clean javafx:run
```

Maven will build the project, attach `src/main/resources/styles.css`, and start the JavaFX application.

## Using the UI

1. **Select Files**
   - Choose an input CSV (must include a column with text—`cleaned_body` by default).
   - Provide/confirm an output CSV path.
2. **Run Analysis**
   - Click **Run Analysis**.
   - Progress bar + percentage shows task status; detail label shows the latest step.
   - Use **Stop** anytime to cancel (Python process and UI state are reset).
3. **Inspect Results**
   - Summary cards show total/positive/neutral/negative counts.
   - Filter by date range, review wrapped columns, and switch charts from the drop-down.

## Troubleshooting

- `python`/`torch` missing: ensure `.venv/bin/python` exists or set `PYTHON_CMD` before launching.
- `numpy 2.x` incompatibility: downgrade inside `.venv` (`pip install "numpy<2"`).
- Slow runs: large CSVs + translation will take time. Increase machine resources or disable translation inside `python/model.py` if not needed.
- JavaFX warnings about `Unsafe` or native access can be ignored on current JDKs.

## Project Structure

```
.
├── pom.xml                           # Maven build configuration
├── run.sh                            # Cross-platform launcher script
├── README.md
│
├── src/main/java/com/app/
│   ├── Main.java                     # Application entry point
│   ├── Controller.java               # Main UI controller (FXML bindings)
│   │
│   ├── config/
│   │   └── AppConstants.java         # Centralized constants and config values
│   │
│   ├── model/
│   │   ├── DataRow.java              # Data model for a single CSV row
│   │   └── AnalysisResult.java       # Analysis result with statistics
│   │
│   ├── service/
│   │   ├── AnalysisService.java      # Orchestrates analysis workflow
│   │   └── PythonService.java        # Executes Python scripts
│   │
│   ├── ui/
│   │   ├── ChartManager.java         # Manages chart creation and updates
│   │   └── UIHelper.java             # UI utilities (dialogs, cell factories)
│   │
│   └── util/
│       ├── CSVParser.java            # CSV reading/writing utilities
│       └── FileUtils.java            # File system utilities
│
├── src/main/resources/
│   ├── app.fxml                      # JavaFX layout definition
│   └── styles.css                    # UI styling
│
└── python/
    ├── model.py                      # Main ML pipeline
    ├── sentiment_model.py            # RoBERTa sentiment classifier
    ├── category_model.py             # E5 embedding-based categorization
    ├── categories.json               # Category definitions
    ├── config.py                     # Python configuration constants
    └── utils.py                      # Python utility functions
```

## Architecture

### Java Layer (JavaFX)
- **Controller**: Handles UI events, delegates to services
- **Services**: Business logic separated from UI
- **Models**: Clean data structures with builder pattern
- **Utilities**: Reusable helper methods

### Python Layer (ML Pipeline)
- **SentimentCategoryModel**: Main class orchestrating analysis
- **sentiment_model**: Loads RoBERTa and provides sentiment classification
- **category_model**: Uses multilingual embeddings for category matching
- **config/utils**: Configuration and helper functions

## License

MIT License - feel free to modify and use for your projects.
