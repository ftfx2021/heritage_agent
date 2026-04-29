package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.EcoProtectionAreaCreateDTO;
import org.example.springboot.dto.command.EcoProtectionAreaUpdateDTO;
import org.example.springboot.dto.response.EcoProtectionAreaResponseDTO;
import org.example.springboot.service.EcoProtectionAreaService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 国家级文化生态保护区管理控制器
 * @author system
 */
@Tag(name = "国家级文化生态保护区管理", description = "国家级文化生态保护区的增删改查操作")
@RequestMapping("/eco-protection-area")
@RestController
@Slf4j
@Validated
public class EcoProtectionAreaController {

    @Resource
    private EcoProtectionAreaService ecoProtectionAreaService;

    @Operation(summary = "分页查询列表")
    @GetMapping("/page")
    public Result<Page<EcoProtectionAreaResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "名称") @RequestParam(required = false) String name,
            @Parameter(description = "地区") @RequestParam(required = false) String region,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<EcoProtectionAreaResponseDTO> result = ecoProtectionAreaService.getPage(current, size, name, region, status);
        return Result.success(result);
    }

    @Operation(summary = "获取所有启用的列表", description = "前台使用")
    @GetMapping("/list/enabled")
    public Result<List<EcoProtectionAreaResponseDTO>> getEnabledList() {
        List<EcoProtectionAreaResponseDTO> list = ecoProtectionAreaService.getEnabledList();
        return Result.success(list);
    }

    @Operation(summary = "获取详情")
    @GetMapping("/{id}")
    public Result<EcoProtectionAreaResponseDTO> getById(
            @Parameter(description = "ID") @PathVariable Long id) {
        EcoProtectionAreaResponseDTO dto = ecoProtectionAreaService.getDetailById(id);
        return Result.success(dto);
    }

    @Operation(summary = "创建")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody EcoProtectionAreaCreateDTO dto) {
        log.info("创建国家级文化生态保护区: {}", dto.getName());
        ecoProtectionAreaService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody EcoProtectionAreaUpdateDTO dto) {
        log.info("更新国家级文化生态保护区: {}", dto.getId());
        ecoProtectionAreaService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "ID") @PathVariable Long id) {
        log.info("删除国家级文化生态保护区，ID: {}", id);
        ecoProtectionAreaService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        ecoProtectionAreaService.updateStatus(id, status);
        return Result.success();
    }
}
