package com.smartbiz.smartbiz_backend.service;

import com.smartbiz.smartbiz_backend.dto.response.AIResponse;

public interface AIService {

    AIResponse businessInsight(Long businessId, String question);

    AIResponse generateEmail(Long businessId, String context);

    AIResponse generateMarketingPost(Long businessId, String context);

    AIResponse summarizeInvoice(Long invoiceId);
}
