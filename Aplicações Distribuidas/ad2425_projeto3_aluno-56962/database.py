import sqlite3

def get_connection():
    return sqlite3.connect("trading_system.db")

def initialize_db():
    with get_connection() as conn:
        cursor = conn.cursor()

        cursor.execute('''
        CREATE TABLE IF NOT EXISTS Assets (
            asset_symbol TEXT PRIMARY KEY,
            asset_name TEXT NOT NULL,
            price REAL NOT NULL,
            available_quantity INTEGER NOT NULL
        )
        ''')

        cursor.execute('''
        CREATE TABLE IF NOT EXISTS Clients (
            client_id INTEGER PRIMARY KEY,
            is_manager BOOLEAN NOT NULL DEFAULT 0,
            balance REAL DEFAULT 0
        )
        ''')

        cursor.execute('''
        CREATE TABLE IF NOT EXISTS ClientAssets (
            client_id INTEGER NOT NULL,
            asset_symbol TEXT NOT NULL,
            quantity INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY (client_id) REFERENCES Clients(client_id),
            FOREIGN KEY (asset_symbol) REFERENCES Assets(asset_symbol),
            PRIMARY KEY (client_id, asset_symbol)
        )
        ''')

        cursor.execute('''
        CREATE TABLE IF NOT EXISTS Transactions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            client_id INTEGER NOT NULL,
            asset_symbol TEXT NOT NULL,
            type TEXT NOT NULL, -- e.g., 'BUY' or 'SELL'
            quantity INTEGER NOT NULL,
            price REAL NOT NULL,
            timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (client_id) REFERENCES Clients(client_id),
            FOREIGN KEY (asset_symbol) REFERENCES Assets(asset_symbol)
        )
        ''')

        # Insert manager record if it doesn't exist
        cursor.execute('''
            INSERT OR IGNORE INTO Clients (client_id, is_manager, balance)
            VALUES (0, 1, 0)
        ''')

        conn.commit()

# Call this at module import
initialize_db()