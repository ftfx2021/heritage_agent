package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.EcoDemoBaseCreateDTO;
import org.example.springboot.dto.command.EcoDemoBaseUpdateDTO;
import org.example.springboot.dto.response.EcoDemoBaseResponseDTO;
import org.example.springboot.service.EcoDemoBaseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 保护示范基地管理控制器
 * @author system
 */
@Tag(name = "保护示范基地管理", description = "保护示范基地的增删改查操作")
@RequestMapping("/eco-demo-base")
@RestController
@Slf4j
@Validated
public class EcoDemoBaseController {

    @Resource
    private EcoDemoBaseService ecoDemoBaseService;

    @Operation(summary = "分页查询列表")
    @GetMapping("/page")
    public Result<Page<EcoDemoBaseResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "基地名称") @RequestParam(required = false) String baseName,
            @Parameter(description = "省份") @RequestParam(required = false) String province,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<EcoDemoBaseResponseDTO> result = ecoDemoBaseService.getPage(current, size, baseName, province, status);
        return Result.success(result);
    }

    @Operation(summary = "获取所有启用的列表", description = "前台使用")
    @GetMapping("/list/enabled")
    public Result<List<EcoDemoBaseResponseDTO>> getEnabledList() {
        List<EcoDemoBaseResponseDTO> list = ecoDemoBaseService.getEnabledList();
        return Result.success(list);
    }

    @Operation(summary = "创建")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody EcoDemoBaseCreateDTO dto) {
        log.info("创建保护示范基地: {}", dto.getBaseName());
        ecoDemoBaseService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody EcoDemoBaseUpdateDTO dto) {
        log.info("更新保护示范基地: {}", dto.getId());
        ecoDemoBaseService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "ID") @PathVariable Long id) {
        log.info("删除保护示范基地，ID: {}", id);
        ecoDemoBaseService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        ecoDemoBaseService.updateStatus(id, status);
        return Result.success();
    }
}
