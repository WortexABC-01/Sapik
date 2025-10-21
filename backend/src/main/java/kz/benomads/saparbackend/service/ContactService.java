package kz.benomads.saparbackend.service;

import kz.benomads.saparbackend.dto.ContactMessageRequest;

public interface ContactService {
    
    /**
     * Sends a contact message to the appropriate channel (email, Telegram, etc.)
     * 
     * @param request The contact message details
     */
    void sendContactMessage(ContactMessageRequest request);
} 