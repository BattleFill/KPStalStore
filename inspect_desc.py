from pathlib import Path\ntext = Path('web/src/main.jsx').read_text(encoding='utf-8')\npattern = '{item.description ?  : '-'}'\nprint(pattern in text)
