package com.elu.wihauthservice.feign;

import com.elu.wihauthservice.feign.dto.ProjectSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "wih-project-service", url = "http://wih-project-service:8050")
public interface ProjectFeginCleint {

    @GetMapping("/open-feign/project/project-summary")
    public ResponseEntity<List<ProjectSummaryDto>> getProjectSummary();
}
