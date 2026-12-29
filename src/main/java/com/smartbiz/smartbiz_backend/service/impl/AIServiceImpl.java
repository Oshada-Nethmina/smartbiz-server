package com.smartbiz.smartbiz_backend.service.impl;

import com.smartbiz.smartbiz_backend.constants.AppConstants;
import com.smartbiz.smartbiz_backend.dto.response.AIResponse;
import com.smartbiz.smartbiz_backend.dto.response.InvoiceResponse;
import com.smartbiz.smartbiz_backend.entity.AIRequest;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.enums.AIRequestType;
import com.smartbiz.smartbiz_backend.exception.ResourceNotFoundException;
import com.smartbiz.smartbiz_backend.repository.AIRequestRepo;
import com.smartbiz.smartbiz_backend.repository.BusinessRepo;
import com.smartbiz.smartbiz_backend.repository.FinanceRepo;
import com.smartbiz.smartbiz_backend.repository.SalesRepo;
import com.smartbiz.smartbiz_backend.security.AccessGuard;
import com.smartbiz.smartbiz_backend.service.AIService;
import com.smartbiz.smartbiz_backend.service.InvoiceService;
import com.smartbiz.smartbiz_backend.service.OpenAIService;
import com.smartbiz.smartbiz_backend.service.SubscriptionValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {
    private final OpenAIService openAIService;
    private final SalesRepo salesRepo;
    private final FinanceRepo financeRepo;
    private final AIRequestRepo aiRequestRepo;
    private final BusinessRepo businessRepo;
    private final SubscriptionValidationService subscriptionValidationService;
    private final AccessGuard accessGuard;
    private final InvoiceService invoiceService;

    @Override
    public AIResponse businessInsight(Long businessId, String question) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateAI(businessId);
        Business business = businessRepo.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business"));
        String context = buildBusinessContext(businessId, business.getName());
        String answer = openAIService.complete(
                "You are a helpful business analyst AI for SmartBiz. Answer questions about the business based on the context. Be concise and actionable.",
                "Business Context:\n" + context + "\n\nQuestion: " + question
        );
        saveAIRequest(businessId, AIRequestType.INSIGHT, question, answer);
        return toResponse(AIRequestType.INSIGHT, answer);
    }

    @Override
    public AIResponse generateEmail(Long businessId, String context) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateAI(businessId);
        String result = openAIService.complete(
                "You are a professional email writer for a business. Write a clear, professional email based on the given context.",
                context
        );
        saveAIRequest(businessId, AIRequestType.EMAIL, context, result);
        return toResponse(AIRequestType.EMAIL, result);
    }

    @Override
    public AIResponse generateMarketingPost(Long businessId, String context) {
        accessGuard.requireBusiness(businessId);
        subscriptionValidationService.validateAI(businessId);
        String result = openAIService.complete(
                "You are a creative social media content writer. Generate engaging marketing content for a small business.",
                context
        );
        saveAIRequest(businessId, AIRequestType.MARKETING, context, result);
        return toResponse(AIRequestType.MARKETING, result);
    }

    @Override
    public AIResponse summarizeInvoice(Long invoiceId) {
        InvoiceResponse invoice = invoiceService.findInvoice(invoiceId); // also checks access
        Long businessId = salesRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice")).getBusiness().getBusinessId();
        subscriptionValidationService.validateAI(businessId);
        String result = openAIService.complete(
                "You are a helpful assistant. Summarize this invoice in simple, clear terms for a business owner.",
                describeInvoice(invoice)
        );
        saveAIRequest(businessId, AIRequestType.INVOICE_SUMMARY, "Invoice #" + invoiceId, result);
        return toResponse(AIRequestType.INVOICE_SUMMARY, result);
    }


    private String describeInvoice(InvoiceResponse invoice) {
        String items = invoice.getItems().stream()
                .map(i -> String.format("- %s: %d x LKR %.2f = LKR %.2f",
                        i.getProductName(), i.getQuantity(), i.getPrice(), i.getSubtotal()))
                .collect(Collectors.joining("\n"));
        return String.format("Invoice #%d\nCustomer: %s\nDate: %s\nPayment method: %s\nItems:\n%s\nTotal: LKR %.2f",
                invoice.getId(), invoice.getCustomerName(), invoice.getCreatedAt(),
                invoice.getPaymentMethod(), items, invoice.getTotalAmount());
    }

    private String buildBusinessContext(Long businessId, String bizName) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusMonths(1);
        Double revenue = salesRepo.sumTotalByBusinessIdAndDateBetween(businessId, start, now);
        Double expenses = financeRepo.sumByBusinessIdAndDateBetween(businessId, start, now);
        return String.format("Business: %s\nRevenue (last 30 days): LKR %.2f\nExpenses (last 30 days): LKR %.2f\nNet Profit: LKR %.2f",
                bizName, revenue != null ? revenue : 0, expenses != null ? expenses : 0,
                (revenue != null ? revenue : 0) - (expenses != null ? expenses : 0));
    }

    private AIResponse toResponse(AIRequestType type, String result) {
        return AIResponse.builder().result(result).type(type).generatedAt(LocalDateTime.now()).build();
    }

    private void saveAIRequest(Long businessId, AIRequestType type, String prompt, String response) {
        try {
            Business business = businessRepo.findById(businessId).orElseThrow();
            aiRequestRepo.save(AIRequest.builder().type(type)
                    // longer prompts do not fit the database column
                    .prompt(prompt.length() > AppConstants.MAX_SAVED_PROMPT_LENGTH
                            ? prompt.substring(0, AppConstants.MAX_SAVED_PROMPT_LENGTH) : prompt)
                    .user(accessGuard.currentUser().orElse(null)).response(response)
                    .business(business).date(LocalDateTime.now()).build());
        } catch (Exception e) {
            log.warn("Could not record the AI request", e);
        }
    }
}
