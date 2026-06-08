import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import java.util.*;

public class SecureVault {
    private static final String AUTHOR = "Vinnias Mbuthia (TechGlobal)";
    private static final String PORTFOLIO = "https://vinnius-portfolio-4bcd.vercel.app/";
    private static final String VERSION = "1.0.0";
    private static final String VAULT_FILE = "vault.enc";
    private static final String SALT_FILE = "salt.enc";
    
    private static Scanner scanner = new Scanner(System.in);
    private static SecretKey masterKey;
    private static ArrayList<Credential> credentials = new ArrayList<>();
    private static boolean unlocked = false;

    static class Credential implements Serializable {
        String site;
        String username;
        String password;
        String notes;
        long created;
        Credential(String site, String username, String password, String notes) {
            this.site = site; this.username = username;
            this.password = password; this.notes = notes;
            this.created = System.currentTimeMillis();
        }
    }

    public static void main(String[] args) {
        clearScreen();
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║        🔒 SECUREVAULT PASSWORD MANAGER        ║");
        System.out.println("║        v" + VERSION + " - Built by " + AUTHOR + "      ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        File vaultFile = new File(VAULT_FILE);
        if (vaultFile.exists()) unlockVault(); else createNewVault();
        if (unlocked) mainMenu();
    }

    static void createNewVault() {
        System.out.println("\n  🔐 CREATE NEW VAULT");
        System.out.print("  Enter master password: ");
        String pass1 = readPassword();
        System.out.print("  Confirm master password: ");
        String pass2 = readPassword();
        if (!pass1.equals(pass2)) { System.out.println("  ❌ Passwords don't match!"); return; }
        if (pass1.length() < 8) { System.out.println("  ❌ Must be at least 8 characters!"); return; }
        try {
            byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
            masterKey = deriveKey(pass1, salt);
            Files.write(Paths.get(SALT_FILE), salt);
            saveVault(); unlocked = true;
            System.out.println("  ✅ Vault created! Remember your master password.");
        } catch (Exception e) { System.out.println("  ❌ Error: " + e.getMessage()); }
    }

    static void unlockVault() {
        System.out.print("\n  🔓 Enter master password: ");
        String pass = readPassword();
        try {
            byte[] salt = Files.readAllBytes(Paths.get(SALT_FILE));
            masterKey = deriveKey(pass, salt);
            loadVault(); unlocked = true;
            System.out.println("  ✅ Vault unlocked! " + credentials.size() + " credentials loaded.");
        } catch (Exception e) { System.out.println("  ❌ Wrong password!"); }
    }

    static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100000, 256);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), "AES");
    }

    static void saveVault() throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, masterKey);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(credentials); oos.close();
        byte[] encrypted = cipher.doFinal(bos.toByteArray());
        Files.write(Paths.get(VAULT_FILE), encrypted);
    }

    @SuppressWarnings("unchecked")
    static void loadVault() throws Exception {
        byte[] encrypted = Files.readAllBytes(Paths.get(VAULT_FILE));
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, masterKey);
        byte[] decrypted = cipher.doFinal(encrypted);
        ByteArrayInputStream bis = new ByteArrayInputStream(decrypted);
        ObjectInputStream ois = new ObjectInputStream(bis);
        credentials = (ArrayList<Credential>) ois.readObject(); ois.close();
    }

    static void mainMenu() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║  1. ➕ Add   2. 📋 View   3. 🔍 Search       ║");
            System.out.println("║  4. 🗑 Delete 5. 🔑 Generate 6. 📊 Strength  ║");
            System.out.println("║  7. 💾 Backup 8. 🔒 Lock    9. 🚪 Exit       ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            System.out.print("  Choose (1-9): ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": addCredential(); break;
                case "2": viewCredentials(); break;
                case "3": searchCredential(); break;
                case "4": deleteCredential(); break;
                case "5": generatePassword(); break;
                case "6": checkPasswordStrength(); break;
                case "7": backupVault(); break;
                case "8": unlocked = false; System.out.println("  🔒 Locked."); return;
                case "9": try { saveVault(); } catch (Exception e) {}
                    System.out.println("  👋 Built by " + AUTHOR + "\n  " + PORTFOLIO); return;
                default: System.out.println("  ❌ Invalid!"); 
            }
        }
    }

    static void addCredential() {
        System.out.print("\n  Site: "); String site = scanner.nextLine().trim();
        System.out.print("  Username: "); String user = scanner.nextLine().trim();
        System.out.print("  Password (or Enter to generate): "); String pass = readPassword();
        if (pass.isEmpty()) { pass = generateRandomPassword(16); System.out.println("  🔑 Generated: " + pass); }
        System.out.print("  Notes: "); String notes = scanner.nextLine().trim();
        credentials.add(new Credential(site, user, pass, notes));
        try { saveVault(); } catch (Exception e) {}
        System.out.println("  ✅ Saved!");
    }

    static void viewCredentials() {
        if (credentials.isEmpty()) { System.out.println("\n  📋 No credentials."); return; }
        System.out.printf("\n  %-4s %-20s %-20s %-10s\n", "#", "Site", "Username", "Password");
        for (int i = 0; i < credentials.size(); i++) {
            Credential cr = credentials.get(i);
            String mp = cr.password.substring(0, Math.min(3, cr.password.length())) + "****";
            System.out.printf("  %-4d %-20s %-20s %-10s\n", i+1, trunc(cr.site,20), trunc(cr.username,20), mp);
        }
        System.out.print("  Enter # to reveal (0 to cancel): ");
        try {
            int n = Integer.parseInt(scanner.nextLine().trim());
            if (n > 0 && n <= credentials.size()) {
                Credential cr = credentials.get(n-1);
                System.out.println("\n  Site: " + cr.site + "\n  Username: " + cr.username + "\n  Password: " + cr.password + "\n  Notes: " + cr.notes);
            }
        } catch (NumberFormatException e) {}
    }

    static void searchCredential() {
        System.out.print("\n  🔍 Search: "); String term = scanner.nextLine().trim().toLowerCase();
        int found = 0;
        for (Credential cr : credentials) {
            if (cr.site.toLowerCase().contains(term) || cr.username.toLowerCase().contains(term)) {
                System.out.println("  " + cr.site + " | " + cr.username); found++;
            }
        }
        System.out.println("  Found " + found + " match(es).");
    }

    static void deleteCredential() {
        viewCredentials();
        if (credentials.isEmpty()) return;
        System.out.print("  Delete #: ");
        try {
            int n = Integer.parseInt(scanner.nextLine().trim());
            if (n > 0 && n <= credentials.size()) {
                credentials.remove(n-1);
                try { saveVault(); } catch (Exception e) {}
                System.out.println("  ✅ Deleted.");
            }
        } catch (NumberFormatException e) {}
    }

    static void generatePassword() {
        System.out.print("  Length (default 16): "); int len = 16;
        try { len = Integer.parseInt(scanner.nextLine().trim()); } catch (NumberFormatException e) {}
        String pass = generateRandomPassword(len);
        System.out.println("  Password: " + pass + "\n  Strength: " + evaluateStrength(pass));
    }

    static String generateRandomPassword(int len) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:,.<>?";
        SecureRandom r = new SecureRandom(); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }

    static void checkPasswordStrength() {
        System.out.print("  Password: "); String pass = readPassword();
        System.out.println("  Strength: " + evaluateStrength(pass) + " | Length: " + pass.length() + " | Entropy: ~" + calcEntropy(pass) + " bits");
    }

    static String evaluateStrength(String pass) {
        int s = 0;
        if (pass.length()>=8) s++; if (pass.length()>=12) s++; if (pass.length()>=16) s++;
        if (pass.matches(".*[A-Z].*")) s++; if (pass.matches(".*[a-z].*")) s++;
        if (pass.matches(".*[0-9].*")) s++; if (pass.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?].*")) s++;
        return s<=2?"WEAK ❌":s<=4?"MODERATE ⚠️":s<=6?"STRONG ✅":"VERY STRONG 💪";
    }

    static int calcEntropy(String pass) {
        int pool = 0;
        if (pass.matches(".*[a-z].*")) pool+=26; if (pass.matches(".*[A-Z].*")) pool+=26;
        if (pass.matches(".*[0-9].*")) pool+=10; if (pass.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?].*")) pool+=32;
        return (int)(pass.length()*(Math.log(pool)/Math.log(2)));
    }

    static void backupVault() {
        try {
            String bf = "vault_backup_" + System.currentTimeMillis() + ".enc";
            Files.copy(Paths.get(VAULT_FILE), Paths.get(bf));
            System.out.println("  💾 Backup: " + bf);
        } catch (Exception e) { System.out.println("  ❌ Failed."); }
    }

    static String readPassword() { return scanner.nextLine().trim(); }
    static String trunc(String s, int l) { return s.length()>l?s.substring(0,l-3)+"...":s; }
    static void clearScreen() { System.out.print("\033[H\033[2J"); System.out.flush(); }
}
