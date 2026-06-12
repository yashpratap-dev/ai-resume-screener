<div align="center">

# 🤖 AI Resume Screener API

### AI-Powered Resume Analysis & Job Description Matching Engine

[![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![Groq](https://img.shields.io/badge/AI-Groq%20LLaMA%203-purple?style=flat-square)](https://groq.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)]()

</div>

---

## 📖 Overview

**AI Resume Screener API** is a backend system that automates resume screening using Large Language Models. It extracts text from uploaded PDF resumes, leverages **Groq's LLaMA 3** model via **Spring AI** to identify skills, experience, and education, and intelligently scores candidates against job descriptions — complete with category-wise breakdowns and hiring recommendations.

Built with a clean, layered Spring Boot architecture, secured with JWT authentication, and fully documented via Swagger.

---

## ✨ Key Features

| Feature | Description |
|---|---|
| 🔐 **JWT Authentication** | Secure register/login flow with access & refresh tokens |
| 📄 **PDF Resume Parsing** | Extracts raw text from resumes using Apache PDFBox |
| 🧠 **AI-Powered Analysis** | LLM extracts structured skills, experience, education & summary |
| 🎯 **JD Matching & Scoring** | Scores resumes 0–100 vs job descriptions with category breakdowns |
| 📊 **Smart Dashboards** | Paginated, score-filtered views of resumes & screenings |
| 👮 **Role-Based Access** | Separate USER and ADMIN privilege levels |
| 📑 **Interactive API Docs** | Full Swagger / OpenAPI 3 documentation |

---

## 🛠️ Tech Stack

<div align="center">

| Layer | Technology |
|:---:|:---:|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2 |
| **Security** | Spring Security + JWT |
| **Database** | PostgreSQL + Spring Data JPA |
| **AI Engine** | Spring AI + Groq (LLaMA 3 - 8B) |
| **PDF Parsing** | Apache PDFBox |
| **Documentation** | SpringDoc OpenAPI / Swagger UI |
| **Build Tool** | Maven |

</div>

---

## 🏗️ Architecture
