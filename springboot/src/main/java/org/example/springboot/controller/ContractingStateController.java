package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.ContractingStateCreateDTO;
import org.example.springboot.dto.command.ContractingStateUpdateDTO;
import org.example.springboot.dto.response.ContractingStateResponseDTO;
import org.example.springboot.service.ContractingStateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 缔约国管理控制器
 * @author system
 */
@Tag(name = "缔约国管理", description = "缔约国的增删改查操作")
@RequestMapping("/contracting-state")
@RestController
@Slf4j
@Validated
public class ContractingStateController {

    @Resource
    private ContractingStateService contractingStateService;

    @Operation(summary = "分页查询缔约国列表")
    @GetMapping("/page")
    public Result<Page<ContractingStateResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "国家名称") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(contractingStateService.getPage(current, size, name, status));
    }

    @Operation(summary = "获取所有启用的缔约国列表", description = "前台使用")
    @GetMapping("/list/enabled")
    public Result<List<ContractingStateResponseDTO>> getEnabledList() {
        return Result.success(contractingStateService.getEnabledList());
    }

    @Operation(summary = "创建缔约国")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ContractingStateCreateDTO dto) {
        contractingStateService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新缔约国")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody ContractingStateUpdateDTO dto) {
        contractingStateService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除缔约国")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "缔约国ID") @PathVariable Long id) {
        contractingStateService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新缔约国状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "缔约国ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        contractingStateService.updateStatus(id, status);
        return Result.success();
    }
}
