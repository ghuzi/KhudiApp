# KhudiChat — Offline Android AI Chatbot

An offline Android chatbot with on-device MobileBERT event detection. No internet required — all AI inference runs locally on the device.

## Features
- Real-time schedule-related intent detection (meetings, alarms, reminders, deadlines)
- Fully offline — no internet dependency
- Two-user chat interface
- On-device MobileBERT inference via ONNX Runtime

## Results
- **91% validation accuracy** on event detection
- Optimized for mobile deployment via ONNX Runtime

## Tech Stack
- Kotlin + Jetpack Compose
- MobileBERT (fine-tuned, converted to ONNX)
- ONNX Runtime for Android
- Android Studio

## Model
Fine-tuned MobileBERT model trained on:
- SNIPS Built-in Intents Dataset
- CLINC OOS Dataset
- 500 custom labeled sentences
- Total: ~5,000 labeled sentences

Model weights available on request: ghuzaifarif3@gmail.com

## Related Repository
Training code: https://github.com/ghuzi/KhudiChat_Model
