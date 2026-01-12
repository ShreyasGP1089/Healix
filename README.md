🏥 Healix - AI-Powered Healthcare Platform
Healix is a comprehensive healthcare management platform that combines AI-powered medical assistance, appointment booking, and patient management into a seamless experience. The platform leverages Google's Gemini AI to provide intelligent symptom analysis, medical recommendations, and automated doctor appointment scheduling.

✨ Features
🤖 AI Medical Assistant - Intelligent chatbot powered by Google Gemini for symptom analysis and medical guidance
📸 Image Analysis - Upload images of skin conditions or medical concerns for AI-powered diagnosis
📅 Smart Appointment Booking - Automated doctor matching based on symptoms with real-time availability
🔐 Secure Authentication - JWT-based authentication with role-based access control
👨‍⚕️ Doctor Management - Comprehensive doctor profiles with specializations and availability
💬 Session Persistence - Maintains conversation context across page refreshes
🎯 Symptom Categorization - Intelligent routing to appropriate medical specialists
📧 Email Notifications - Automated appointment confirmations
🏗️ Architecture
The project consists of three main components:

Healix/
├── medi-bot/              # Python FastAPI - AI Chatbot & Medical Analysis
├── Authify-Frontend/      # React + Vite - User Interface
├── Healix-security/       # Java Spring Boot - Authentication & Patient Data
└── booking/               # Appointment Booking RAG System
Technology Stack
Frontend:

React 18 with Vite
React Router for navigation
Bootstrap for UI components
Axios for API communication
Backend (Python):

FastAPI for REST API
Google Generative AI (Gemini) for medical analysis
PostgreSQL for database
Uvicorn ASGI server
Gradio for testing interface
Backend (Java):

Spring Boot 3.x
Spring Security with JWT
PostgreSQL with JPA/Hibernate
Maven for dependency management
