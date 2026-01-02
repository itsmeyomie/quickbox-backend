package com.quickbox.service;

import com.quickbox.dto.QuoteRequestDTO;
import com.quickbox.model.QuoteRequest;
import com.quickbox.repository.QuoteRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuoteService {
    
    @Autowired
    private QuoteRequestRepository quoteRequestRepository;
    
    public QuoteRequest createQuoteRequest(QuoteRequestDTO quoteDTO) {
        QuoteRequest quoteRequest = new QuoteRequest();
        quoteRequest.setName(quoteDTO.getName());
        quoteRequest.setEmail(quoteDTO.getEmail());
        quoteRequest.setContactNumber(quoteDTO.getContactNumber());
        quoteRequest.setServiceType(quoteDTO.getServiceType());
        quoteRequest.setPickupLocation(quoteDTO.getPickupLocation());
        quoteRequest.setDeliveryDestination(quoteDTO.getDeliveryDestination());
        quoteRequest.setPackageWeight(quoteDTO.getPackageWeight());
        quoteRequest.setHeight(quoteDTO.getHeight());
        quoteRequest.setWidth(quoteDTO.getWidth());
        quoteRequest.setLength(quoteDTO.getLength());
        quoteRequest.setAdditionalServices(quoteDTO.getAdditionalServices());
        return quoteRequestRepository.save(quoteRequest);
    }
    
    public List<QuoteRequest> getAllQuoteRequests() {
        return quoteRequestRepository.findAll();
    }
    
    public List<QuoteRequest> getQuoteRequestsByStatus(QuoteRequest.QuoteStatus status) {
        return quoteRequestRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    public QuoteRequest getQuoteRequestById(Long id) {
        return quoteRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quote request not found with id: " + id));
    }
    
    public QuoteRequest updateQuoteStatus(Long id, QuoteRequest.QuoteStatus status) {
        QuoteRequest quoteRequest = getQuoteRequestById(id);
        quoteRequest.setStatus(status);
        return quoteRequestRepository.save(quoteRequest);
    }
    
    public void deleteQuoteRequest(Long id) {
        quoteRequestRepository.deleteById(id);
    }
}



