   # 🎉 Eventora – Event Booking System (Console-Based Java App)
   **Eventora** is a console-based Event Booking Management System built using **Core Java**.  
   It allows users to browse events, book tickets, make payments, and manage bookings, while admins can create events and view analytics.
    This project demonstrates **OOP principles, file handling, JSON persistence, enums, inheritance, and exception handling** in Java.



 🚀 Features

      👤 User (Participant)
      - Sign up & Login  
        - Browse available events (grid view with pagination)  
        - Join events (ticket booking)  
        - Secure payment simulation (UPI / Card / Net Banking)  
        - View personal bookings  
        - Cancel bookings with refund display  

      🛠️ Admin (Event Organizer)
      - Create events (Music, Sports, Tech, Movie, Food, Travel)  
        - Remove events (only if no bookings exist)  
        - View all events  
        - View all bookings with revenue summary  
        - Analytics dashboard:
          - Total events  
          - Total bookings  
          - Total revenue  
          - Payment success/failure stats  



             🧠 Concepts Used
            
            - Object-Oriented Programming (OOP)
              - Abstraction (`Event`, `User`)
              - Inheritance (`MusicEvent`, `Admin`, etc.)
              - Polymorphism (`calculatePrice()` override)
              - Encapsulation  
              - Custom Exception Handling  
              - File Handling with JSON (Gson)  
              - Enums for roles, event types, payments  
              - Collections (`List`, `Map`)  
              - Java Time API (`LocalDate`)  
              - Console UI formatting  


          
           🛠️ Technologies
          
          - **Java (JDK 17+)**  
            - **Gson Library** for JSON storage  
            - Console-based UI (no external frameworks)  



             📂 Project Structure
            
            
            Eventora
            │
            ├── Main.java              → Application entry point
            ├── data/
            │   ├── users.json
            │   ├── events.json
            │   ├── bookings.json
            │   ├── payments.json
            │   └── config.properties
            
            
            All data is automatically created and stored in the **`data/`** folder.
            


           ▶️ How to Run
          
          1️⃣ Compile
          Make sure Gson JAR is added to your project.
          
          bash
          javac -cp gson-2.10.1.jar Main.java
          
          
          2️⃣ Run
          
          bash
          java -cp .;gson-2.10.1.jar Main
          
          
          *(Use `:` instead of `;` on Mac/Linux)*
          
          ---
          
           🔑 Default Admin Account
          
          The system auto-creates an admin if none exists:
          
          
          Email: admin@eventora.com
          Password: admin123
          
          
          ---
          
           💳 Payment Simulation
          
          Payments are simulated with:
          - 85% success rate  
            - Random success/failure  
            - Stored in `payments.json`  
            - Analytics available in admin dashboard  
          
          ---
          
           💰 Pricing Logic Examples
          
          | Event Type | Pricing Rule |
          |------------|-------------|
          | Music      | Base × tickets + ₹100 booking fee |
          | Sports     | Base × tickets + 10% service charge |
          | Tech       | 15% discount for 5+ tickets |
          | Movie      | 18% GST applied |
          | Food       | Base × tickets + ₹50 cover charge |
          | Travel     | 10% discount for 3+ tickets |
          
          ---
          
           📊 Analytics Dashboard Includes
          
          - Total events created  
            - Total bookings made  
            - Total revenue generated  
            - Payment success rate  
            - Successful vs Failed payments  
          
          ---
          
           ⚠️ Limitations (For Learning Scope)
          
          - Passwords are hashed but not securely encrypted  
            - No real payment gateway integration  
            - No GUI (console only)  
            - No concurrency handling  
          
          ---
          
           🌱 Future Improvements
          
          - Add seat categories (VIP, Regular)  
            - Add event search & filters  
            - Email notifications  
            - Real payment gateway API  
            - Web or GUI version (JavaFX / Spring Boot)  
          
          ---
          
           👨‍💻 Author
          
          Developed as a **Core Java OOP practice project** to demonstrate real-world system design using only standard Java concepts.
          
