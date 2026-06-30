package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.RenewalReminderConfig;
import com.frankxie.service.RenewalReminderConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminder-configs")
public class RenewalReminderConfigApiController {

    @Autowired
    private RenewalReminderConfigService service;

    @GetMapping
    public Result<List<RenewalReminderConfig>> list() {
        return Result.success(service.findAll());
    }

    @PutMapping
    public Result<Void> update(@RequestBody List<RenewalReminderConfig> configs) {
        boolean ok = service.batchUpdate(configs);
        return ok ? Result.success("保存成功") : Result.error("保存失败");
    }
}
