# 🔒 SecureVault - Java Password Manager

**AES-256 Encrypted Password Manager for Desktop**

Built by **Vinnias Mbuthia (TechGlobal)** — Kenya Government Cybersecurity Division

Portfolio: [https://vinnius-portfolio-4bcd.vercel.app/](https://vinnius-portfolio-4bcd.vercel.app/)

---

## 🔐 Security Features

- **AES-256-GCM** encryption for all stored credentials
- **PBKDF2WithHmacSHA256** key derivation (100,000 iterations + salt)
- **Master password** authentication — single password to unlock all
- **Encrypted vault file** — credentials never stored in plaintext
- **Password strength checker** with entropy calculation
- **Secure password generator** with configurable length

---

## 📋 Features

- Add credentials (site, username, password, notes)
- View all credentials (password masked until revealed)
- Search by site or username
- Delete credentials
- Generate strong random passwords
- Check password strength with entropy
- Backup encrypted vault

---

## 🚀 Quick Start

### Requirements
- Java 17+

### Compile & Run
```bash
javac src/SecureVault.java -d .
java SecureVault
📂 Files
File	Purpose
vault.enc	AES-256-GCM encrypted credential store
salt.enc	Cryptographic salt for key derivation
vault_backup_*.enc	Encrypted backups
👤 Author
Vinnias Mbuthia
Developer | Programmer | Cybersecurity Expert
Portfolio: https://vinnius-portfolio-4bcd.vercel.app/

📄 License
Free for personal and educational use.
Built with ❤️ in Kenya 🇰🇪
