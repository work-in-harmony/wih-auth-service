package com.elu.wihauthservice.feign;

import com.elu.wihauthservice.feign.dto.SalesReportDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@FeignClient(name = "wih-subscription-service", url = "http://wih-subscription-service:8030") // adjust port
public interface SubscriptionFeignClient {

    @GetMapping("/subscription/report/sales")
    List<Object> getSalesReport(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate
    );

    @GetMapping("/subscription/report/sales-graph")
    public List<SalesReportDto> getSalesGraphReport( @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
                                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
                                                     @RequestParam(defaultValue = "MONTH") String groupBy);
}