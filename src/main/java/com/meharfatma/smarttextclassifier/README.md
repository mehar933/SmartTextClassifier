# Smart Text Classifier API

A Spring Boot REST API that classifies input text into categories such as
Complaint, Query, Feedback, or Other using OpenAI integration with fallback logic.

## OpenAI Integration Note

The application integrates with the OpenAI Chat Completion API.  
If the OpenAI quota is exceeded or billing is unavailable,  
the system gracefully falls back to rule-based classification  
to ensure uninterrupted API functionality.

## API Endpoint

**POST** `/api/classify`

### Request Body
```json
{
  "text": "The service was very slow"
}
