# Password Security Implementation

## How It Works

### 1. Registration Process

When a user registers:

```kotlin
// In UserRepository.registerUser()
1. User enters: username = "john", password = "mypass123"
2. Password gets hashed: 
   val hashedPassword = PasswordHasher.hashPassword("mypass123")
   // Result: "$2a$10$abcd1234...xyz" (60 chars)
3. User object created with hash:
   User(username = "john", passwordHash = "$2a$10$abcd1234...xyz")
4. Saved to database: ONLY the hash is stored, never plain text
```

### 2. Login Process

When a user logs in:

```kotlin
// In UserRepository.loginUser()
1. User enters: username = "john", password = "mypass123"
2. Fetch user from database by username
3. Retrieve stored hash: "$2a$10$abcd1234...xyz"
4. Verify password:
   PasswordHasher.verifyPassword("mypass123", "$2a$10$abcd1234...xyz")
   // BCrypt hashes the input and compares with stored hash
5. If match: Login successful
   If no match: Login failed
```

### 3. BCrypt Algorithm Details

**Why BCrypt?**
- Industry-standard password hashing algorithm
- Automatically generates and stores salt with hash
- Computationally expensive (protects against brute-force)
- Future-proof (can increase cost factor over time)

**Hash Format:**
```
$2a$10$N9qo8uLOickgx2ZMRZoMye1J5YUsANzZ72z0QT7E4LYm8l.3P.K8K
 │   │  │                                                      │
 │   │  │                                                      └─ Hash (31 chars)
 │   │  └──────────────────────────────────────────────────────── Salt (22 chars)
 │   └──────────────────────────────────────────────────────────── Cost factor (10 = 2^10 rounds)
 └──────────────────────────────────────────────────────────────── Algorithm version (2a)
```

### 4. Security Properties

**Salting:**
- Each password gets a unique random salt
- Same password for different users produces different hashes
- Example:
  ```
  User A: password "secret" → $2a$10$abc123...def456
  User B: password "secret" → $2a$10$xyz789...uvw012
  ```

**One-Way Function:**
- Cannot reverse hash to get original password
- Can only verify by hashing input and comparing

**Constant-Time Comparison:**
- Prevents timing attacks
- Comparison time doesn't reveal how many characters match

### 5. Database Storage

**Database Table Schema:**
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    passwordHash TEXT NOT NULL,  -- 60 characters, BCrypt hash
    createdAt INTEGER NOT NULL
)
```

**Example Database Record:**
```json
{
  "id": 1,
  "username": "alice",
  "passwordHash": "$2a$10$N9qo8uLOickgx2ZMRZoMye1J5YUsANzZ72z0QT7E4LYm8l.3P.K8K",
  "createdAt": 1699459200000
}
```

**IMPORTANT:** 
- ❌ Password "mypassword" is NEVER in the database
- ✅ Only hash "$2a$10$..." is stored

### 6. Attack Prevention

**Rainbow Tables:**
- Pre-computed tables of password hashes
- **Protection:** Salt makes rainbow tables useless
- Each password has unique hash due to unique salt

**Brute Force:**
- Trying every possible password
- **Protection:** BCrypt is slow by design (configurable cost)
- 10 rounds = 2^10 = 1024 iterations
- Makes brute force attacks very time-consuming

**Dictionary Attacks:**
- Trying common passwords from a list
- **Protection:** Computational cost + salt
- Even common passwords take time to verify

### 7. Code Implementation

**PasswordHasher.kt:**
```kotlin
object PasswordHasher {
    private val encoder = BCryptPasswordEncoder()
    
    // Hashing: Plain text → Hash
    fun hashPassword(password: String): String {
        return encoder.encode(password)
        // Input:  "mypassword"
        // Output: "$2a$10$N9qo8uLO..."
    }
    
    // Verification: Plain text + Hash → Boolean
    fun verifyPassword(plainPassword: String, hashedPassword: String): Boolean {
        return encoder.matches(plainPassword, hashedPassword)
        // Input:  "mypassword", "$2a$10$N9qo8uLO..."
        // Output: true/false
    }
}
```

### 8. Testing Security

To verify passwords are hashed, you can:

1. **View Database via ADB:**
```bash
adb shell
run-as com.example.vautly
cd databases
sqlite3 vautly_database
SELECT * FROM users;
```

You'll see something like:
```
1|alice|$2a$10$N9qo8uLOickgx2ZMRZoMye1J5YUsANzZ72z0QT7E4LYm8l.3P.K8K|1699459200000
```

2. **Check Hash Properties:**
- Always 60 characters long
- Always starts with "$2a$10$"
- Different every time (due to unique salt)

### 9. Best Practices Implemented

✅ **Never store plain text passwords**
✅ **Use strong hashing algorithm (BCrypt)**
✅ **Automatic salt generation**
✅ **Input validation (min length)**
✅ **Secure password comparison**
✅ **Async operations (don't block UI)**
✅ **Error handling without revealing security details**

### 10. What Happens If Database Is Compromised?

Even if an attacker gets the database:
- They see hashes, not passwords
- Cannot reverse hashes to get passwords
- Would need to brute-force each password individually
- BCrypt's cost factor makes this extremely slow
- Users with strong passwords are safe

**Example:**
```
Attacker gets: "$2a$10$N9qo8uLOickgx2ZMRZoMye..."
Attacker cannot determine: "mypassword"
```

---

## Summary

Your app implements **industry-standard password security**:
1. ✅ Passwords are hashed using BCrypt
2. ✅ Each password gets a unique salt
3. ✅ Hashes are stored, never plain text
4. ✅ Verification is secure and constant-time
5. ✅ Protected against common attacks

**The user's password is NEVER stored or logged in plain text anywhere in the system.**
