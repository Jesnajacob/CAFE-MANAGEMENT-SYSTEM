================================================
  GOLDEN BREW — CAFÉ MANAGEMENT SYSTEM
  Complete Java Swing + Oracle DB Application
================================================

FILES INCLUDED:
  src/cafemanagement/
    - Main.java              Entry point
    - LoginFrame.java        Login screen (with café background)
    - MenuFrame.java         Menu & order management
    - PaymentFrame.java      Payment & receipt printing
    - AdminDashboard.java    Admin panel (sales, menu, staff)
    - DatabaseHelper.java    All SQL operations
    - DBConnection.java      Oracle JDBC connection
    - CafeResources.java     Embedded background image
    - OrderItem.java         Order item data model

  cafe_setup.sql             Run this FIRST in SQL*Plus (fresh install)
  cafe_setup_update.sql      Run this if upgrading existing tables

================================================
  SETUP INSTRUCTIONS
================================================

STEP 1 — Oracle Database
  Open SQL*Plus and run:
  > connect C##JESNA/yourpassword@XE
  > @cafe_setup.sql

STEP 2 — Add JDBC Driver in NetBeans
  - Download ojdbc8.jar from Oracle website
  - Right-click Libraries → Add JAR/Folder → ojdbc8.jar

STEP 3 — Configure Connection
  Open DBConnection.java and set:
  HOST    = "localhost"
  PORT    = "1521"
  SID     = "XE"
  DB_USER = "C##JESNA"      ← your Oracle username
  DB_PASS = "yourpassword"  ← your Oracle password

STEP 4 — Run
  Clean and Build (Shift+F11) then Run (F6)

================================================
  LOGIN CREDENTIALS
================================================
  Admin : admin / admin123   (goes to Admin Dashboard)
  Staff : staff / staff123   (goes to Menu screen)

================================================
  FEATURES
================================================
  ✓ Fullscreen dark gold luxury UI
  ✓ Café background photo on login & nav
  ✓ Admin Dashboard — sales, orders, menu, staff
  ✓ Menu Manager — add/edit/disable items
  ✓ Staff Manager — add/remove/change passwords
  ✓ Payment — Cash, Card, UPI
  ✓ Receipt printing
  ✓ Oracle DB — all data saved to 5 tables
  ✓ Offline fallback mode if DB unavailable

================================================
  DATABASE TABLES
================================================
  CAFE_USERS        Login accounts
  CAFE_MENU         Menu items & prices
  CAFE_ORDERS       Order headers
  CAFE_ORDER_ITEMS  Line items per order
  CAFE_PAYMENTS     Payment records

================================================
