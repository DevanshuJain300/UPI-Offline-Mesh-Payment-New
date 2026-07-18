# 🏦 DJ's UPI Offline Mesh Payment System

> Built from scratch by **Devanshu Jain (DJ)**

A Spring Boot backend simulating offline UPI payments
routed through an encrypted mesh network —
no internet needed on the sender's device.

---

## 💡 How It Works

You're in a basement with zero connectivity.
You send ₹500 to your friend.

Your Phone → Encrypts payment
↓
Nearby Phone → Receives packet, hops it forward
↓
Some Phone gets 4G → Uploads to backend
↓
Backend → Decrypts, validates, SETTLES ✅

---

## 🛠️ Tech Stack

| Technology      | Purpose                      |
|----------------|------------------------------|
| Java 17         | Core language                |
| Spring Boot 3.3 | Backend framework            |
| AES-256-GCM     | Payment payload encryption   |
| RSA-OAEP 2048   | AES key encryption           |
| H2 Database     | In-memory transaction ledger |
| Spring Data JPA | Database ORM                 |
| Thymeleaf       | Live dashboard UI            |
| Maven           | Build tool                   |

---

## 🔐 Key Features

- ✅ Hybrid encryption — RSA-OAEP + AES-256-GCM
- ✅ Idempotent settlement — no double payments
- ✅ TTL-based packet expiry
- ✅ Optimistic locking on accounts
- ✅ SHA-256 packet hashing
- ✅ Live web dashboard

---

## 🚀 How to Run

Requirements — JDK 17, Maven

```bash
git clone https://github.com/YOUR-/UPI-Offline-Mesh-Payment.git
cd UPI-Offline-Mesh-Payment
./mvnw spring-boot:run
```

Open browser → http://localhost:8080

---

## 👨‍💻 Author

**Devanshu Jain (DJ)**
- GitHub: [github.com/DevanshuJain300](https://github.com/DevanshuJain300)
- LinkedIn: [linkedin.com/in/Devanshu Jain](https://www.linkedin.com/in/devanshu-jain-a2664326b/)