package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.PolicyCreateDTO;
import org.example.springboot.dto.command.PolicyUpdateDTO;
import org.example.springboot.dto.response.PolicyResponseDTO;
import org.example.springboot.entity.Policy;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.PolicyMapper;
import org.example.springboot.service.convert.PolicyConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 政策法规服务类
 * @author system
 */
@Slf4j
@Service
public class PolicyService extends ServiceImpl<PolicyMapper, Policy> {

    /**
     * 分页查询政策列表
     */
    public Page<PolicyResponseDTO> getPolicyPage(Long current, Long size, String keyword,
            Integer majorCategory, Integer level, Integer subCategory, Integer publishYear, Integer status) {
        log.info("分页查询政策列表，页码: {}, 大小: {}", current, size);

        Page<Policy> page = new Page<>(current, size);
        LambdaQueryWrapper<Policy> wrapper = buildQueryWrapper(keyword, majorCategory, level, subCategory, publishYear, status);
        wrapper.orderByDesc(Policy::getPublishYear).orderByDesc(Policy::getCreateTime);

        Page<Policy> policyPage = page(page, wrapper);
        List<PolicyResponseDTO> dtoList = PolicyConvert.toResponseDTOList(policyPage.getRecords());

        Page<PolicyResponseDTO> result = new Page<>();
        result.setCurrent(policyPage.getCurrent());
        result.setSize(policyPage.getSize());
        result.setTotal(policyPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台查询启用的政策列表（分页）
     */
    public Page<PolicyResponseDTO> getEnabledPolicyPage(Long current, Long size, String keyword,
            Integer majorCategory, Integer level, Integer subCategory, Integer publishYear) {
        log.info("前台查询政策列表，页码: {}, 大小: {}", current, size);

        Page<Policy> page = new Page<>(current, size);
        LambdaQueryWrapper<Policy> wrapper = buildQueryWrapper(keyword, majorCategory, level, subCategory, publishYear, 1);
        wrapper.orderByDesc(Policy::getPublishYear).orderByDesc(Policy::getCreateTime);

        Page<Policy> policyPage = page(page, wrapper);
        List<PolicyResponseDTO> dtoList = PolicyConvert.toResponseDTOList(policyPage.getRecords());

        Page<PolicyResponseDTO> result = new Page<>();
        result.setCurrent(policyPage.getCurrent());
        result.setSize(policyPage.getSize());
        result.setTotal(policyPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 获取所有不重复的发布年份列表（前台筛选用）
     */
    public List<Integer> getPublishYears() {
        List<Policy> policies = list(new LambdaQueryWrapper<Policy>()
                .eq(Policy::getStatus, 1)
                .select(Policy::getPublishYear)
                .groupBy(Policy::getPublishYear)
                .orderByDesc(Policy::getPublishYear));
        return policies.stream().map(Policy::getPublishYear).collect(Collectors.toList());
    }

    /**
     * 根据ID获取政策详情
     */
    public PolicyResponseDTO getPolicyById(Long id) {
        log.info("获取政策详情，ID: {}", id);
        Policy policy = getById(id);
        if (policy == null) {
            throw new BusinessException("政策不存在");
        }
        return PolicyConvert.toResponseDTO(policy);
    }

    /**
     * 创建政策
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPolicy(PolicyCreateDTO dto) {
        log.info("创建政策，标题: {}", dto.getTitle());
        Policy policy = PolicyConvert.toEntity(dto);
        save(policy);
        log.info("创建政策成功，ID: {}", policy.getId());
    }

    /**
     * 更新政策
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePolicy(PolicyUpdateDTO dto) {
        log.info("更新政策，ID: {}", dto.getId());
        Policy existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("政策不存在");
        }
        Policy policy = PolicyConvert.toEntity(dto);
        updateById(policy);
        log.info("更新政策成功");
    }

    /**
     * 删除政策
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePolicy(Long id) {
        log.info("删除政策，ID: {}", id);
        Policy policy = getById(id);
        if (policy == null) {
            throw new BusinessException("政策不存在");
        }
        removeById(id);
        log.info("删除政策成功");
    }

    /**
     * 更新政策状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新政策状态，ID: {}, 状态: {}", id, status);
        Policy policy = getById(id);
        if (policy == null) {
            throw new BusinessException("政策不存在");
        }
        policy.setStatus(status);
        updateById(policy);
        log.info("更新政策状态成功");
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Policy> buildQueryWrapper(String keyword, Integer majorCategory,
            Integer level, Integer subCategory, Integer publishYear, Integer status) {
        LambdaQueryWrapper<Policy> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Policy::getTitle, keyword.trim());
        }
        if (majorCategory != null) {
            wrapper.eq(Policy::getMajorCategory, majorCategory);
        }
        if (level != null) {
            wrapper.eq(Policy::getLevel, level);
        }
        if (subCategory != null) {
            wrapper.eq(Policy::getSubCategory, subCategory);
        }
        if (publishYear != null) {
            wrapper.eq(Policy::getPublishYear, publishYear);
        }
        if (status != null) {
            wrapper.eq(Policy::getStatus, status);
        }
        return wrapper;
    }
}
