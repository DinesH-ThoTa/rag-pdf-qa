# 📄 PDF Question Answering Application

A PDF-based Question Answering (QA) application built using Spring Boot and LangChain4j.  
Users can upload a PDF and ask questions to get accurate, context-aware answers strictly derived from the document.

---

## 🛠️ Tech Stack

- Java 17
- Spring Boot
- LangChain4j
- Ollama (LLM & Embeddings)
- Apache PDFBox
- InMemoryEmbeddingStore

---

## 🚀 How It Works (RAG Flow)

### 1. PDF Upload
- PDF is uploaded via a REST API
- Text is extracted using Apache PDFBox

### 2. Text Chunking
- Extracted text is split into smaller chunks (~800 characters)
- Helps improve embedding accuracy and retrieval quality

### 3. Embedding Generation
- Each text chunk is converted into a semantic vector using an embedding model

### 4. Vector Storage
- Generated embeddings are stored in an in-memory vector store

### 5. Question Processing
- User question is converted into an embedding

### 6. Context Retrieval
- Top-K semantically relevant text chunks are retrieved from the vector store

### 7. Answer Generation
- Retrieved context and user question are sent to the LLM
- The LLM answers using **only the provided context**

---

## ✨ Key Features

- Semantic (meaning-based) search
- Hallucination-safe answers
- Clean RAG (Retrieval-Augmented Generation) implementation
- Easy to extend and customize

---

## ⚠️ Limitations

- In-memory vector store (data lost on restart)
- Single PDF support
- No conversation memory

---
