package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.ContractingStateCreateDTO;
import org.example.springboot.dto.command.ContractingStateUpdateDTO;
import org.example.springboot.dto.response.ContractingStateResponseDTO;
import org.example.springboot.entity.ContractingState;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.ContractingStateMapper;
import org.example.springboot.service.convert.ContractingStateConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 缔约国服务类
 * @author system
 */
@Slf4j
@Service
public class ContractingStateService extends ServiceImpl<ContractingStateMapper, ContractingState> {

    /**
     * 分页查询缔约国列表
     */
    public Page<ContractingStateResponseDTO> getPage(Long current, Long size, String name, Integer status) {
        log.info("分页查询缔约国列表，页码: {}, 大小: {}", current, size);
        Page<ContractingState> page = new Page<>(current, size);
        LambdaQueryWrapper<ContractingState> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(ContractingState::getName, name.trim());
        }
        if (status != null) {
            wrapper.eq(ContractingState::getStatus, status);
        }
        wrapper.orderByAsc(ContractingState::getDepositDate);
        Page<ContractingState> entityPage = page(page, wrapper);
        List<ContractingStateResponseDTO> dtoList = ContractingStateConvert.toResponseDTOList(entityPage.getRecords());
        Page<ContractingStateResponseDTO> result = new Page<>();
        result.setCurrent(entityPage.getCurrent());
        result.setSize(entityPage.getSize());
        result.setTotal(entityPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 获取所有启用的缔约国列表（前台使用）
     */
    public List<ContractingStateResponseDTO> getEnabledList() {
        log.info("获取所有启用的缔约国列表");
        List<ContractingState> list = list(new LambdaQueryWrapper<ContractingState>()
                .eq(ContractingState::getStatus, 1)
                .orderByAsc(ContractingState::getDepositDate));
        return ContractingStateConvert.toResponseDTOList(list);
    }

    /**
     * 创建缔约国
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(ContractingStateCreateDTO dto) {
        log.info("创建缔约国，名称: {}", dto.getName());
        validateNameUnique(dto.getName(), null);
        ContractingState entity = ContractingStateConvert.toEntity(dto);
        save(entity);
        log.info("创建缔约国成功，ID: {}", entity.getId());
    }

    /**
     * 更新缔约国
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ContractingStateUpdateDTO dto) {
        log.info("更新缔约国，ID: {}", dto.getId());
        ContractingState existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("缔约国不存在");
        }
        validateNameUnique(dto.getName(), dto.getId());
        ContractingState entity = ContractingStateConvert.toEntity(dto);
        updateById(entity);
        log.info("更新缔约国成功");
    }

    /**
     * 删除缔约国
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除缔约国，ID: {}", id);
        ContractingState entity = getById(id);
        if (entity == null) {
            throw new BusinessException("缔约国不存在");
        }
        removeById(id);
        log.info("删除缔约国成功");
    }

    /**
     * 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新缔约国状态，ID: {}, 状态: {}", id, status);
        ContractingState entity = getById(id);
        if (entity == null) {
            throw new BusinessException("缔约国不存在");
        }
        entity.setStatus(status);
        updateById(entity);
    }

    private void validateNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<ContractingState> wrapper = new LambdaQueryWrapper<ContractingState>()
                .eq(ContractingState::getName, name);
        if (excludeId != null) {
            wrapper.ne(ContractingState::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("缔约国名称已存在");
        }
    }
}
