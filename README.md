# Customer Management System

A full-stack customer management system built with Spring Boot, React, and MariaDB.

## Technologies
- Java 8
- Spring Boot 2.7.0
- React (CDN)
- MariaDB / H2
- Maven
- Apache POI (Excel processing)

## Features
- ✅ Create, Read, Update customers
- ✅ Bulk upload via Excel (1M+ records with batch processing)
- ✅ Multiple mobile numbers per customer
- ✅ Address management with city/country master data
- ✅ Family member relationships
- ✅ REST API endpoints

## Setup Instructions

### Prerequisites
- Java 8
- Maven
- MariaDB (or H2 for testing)

### Run with H2 (No database setup needed)
```bash
mvn spring-boot:run
