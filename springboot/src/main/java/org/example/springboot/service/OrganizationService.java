package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.OrganizationCreateDTO;
import org.example.springboot.dto.command.OrganizationUpdateDTO;
import org.example.springboot.dto.response.OrganizationResponseDTO;
import org.example.springboot.entity.OrgCategory;
import org.example.springboot.entity.Organization;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.OrganizationMapper;
import org.example.springboot.service.convert.OrganizationConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 机构服务类
 * @author system
 */
@Slf4j
@Service
public class OrganizationService extends ServiceImpl<OrganizationMapper, Organization> {

    @Resource
    private OrgCategoryService orgCategoryService;

    /**
     * 分页查询机构列表
     */
    public Page<OrganizationResponseDTO> getOrganizationPage(Long current, Long size, String name, Long categoryId, Integer status) {
        log.info("分页查询机构列表，页码: {}, 大小: {}", current, size);

        Page<Organization> page = new Page<>(current, size);
        LambdaQueryWrapper<Organization> wrapper = new LambdaQueryWrapper<>();

        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Organization::getName, name.trim());
        }
        if (categoryId != null) {
            wrapper.eq(Organization::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Organization::getStatus, status);
        }
        wrapper.orderByDesc(Organization::getCreateTime);

        Page<Organization> orgPage = page(page, wrapper);
        List<OrganizationResponseDTO> dtoList = OrganizationConvert.toResponseDTOList(orgPage.getRecords());

        // 填充分类名称
        fillCategoryName(dtoList);

        Page<OrganizationResponseDTO> result = new Page<>();
        result.setCurrent(orgPage.getCurrent());
        result.setSize(orgPage.getSize());
        result.setTotal(orgPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 根据ID获取机构详情
     */
    public OrganizationResponseDTO getOrganizationById(Long id) {
        log.info("获取机构详情，ID: {}", id);
        Organization org = getById(id);
        if (org == null) {
            throw new BusinessException("机构不存在");
        }
        OrganizationResponseDTO dto = OrganizationConvert.toResponseDTO(org);
        // 填充分类名称
        OrgCategory category = orgCategoryService.getById(dto.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        return dto;
    }

    /**
     * 创建机构
     */
    @Transactional(rollbackFor = Exception.class)
    public void createOrganization(OrganizationCreateDTO dto) {
        log.info("创建机构，名称: {}", dto.getName());

        // 校验分类存在
        OrgCategory category = orgCategoryService.getById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("机构分类不存在");
        }

        // 校验名称唯一
        validateNameUnique(dto.getName(), null);

        Organization org = OrganizationConvert.toEntity(dto);
        save(org);
        log.info("创建机构成功，ID: {}", org.getId());
    }

    /**
     * 更新机构
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrganization(OrganizationUpdateDTO dto) {
        log.info("更新机构，ID: {}", dto.getId());

        Organization existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("机构不存在");
        }

        // 校验分类存在
        OrgCategory category = orgCategoryService.getById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("机构分类不存在");
        }

        validateNameUnique(dto.getName(), dto.getId());

        Organization org = OrganizationConvert.toEntity(dto);
        updateById(org);
        log.info("更新机构成功");
    }

    /**
     * 删除机构
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrganization(Long id) {
        log.info("删除机构，ID: {}", id);
        Organization org = getById(id);
        if (org == null) {
            throw new BusinessException("机构不存在");
        }
        removeById(id);
        log.info("删除机构成功");
    }

    /**
     * 获取所有启用的机构列表（前台使用）
     */
    public List<OrganizationResponseDTO> getEnabledOrganizations() {
        log.info("获取所有启用的机构列表");
        List<Organization> orgs = list(new LambdaQueryWrapper<Organization>()
                .eq(Organization::getStatus, 1)
                .orderByAsc(Organization::getId));
        List<OrganizationResponseDTO> dtoList = OrganizationConvert.toResponseDTOList(orgs);
        fillCategoryName(dtoList);
        return dtoList;
    }

    /**
     * 更新机构状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新机构状态，ID: {}, 状态: {}", id, status);
        Organization org = getById(id);
        if (org == null) {
            throw new BusinessException("机构不存在");
        }
        org.setStatus(status);
        updateById(org);
        log.info("更新机构状态成功");
    }

    /**
     * 填充分类名称
     */
    private void fillCategoryName(List<OrganizationResponseDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) return;

        List<Long> categoryIds = dtoList.stream()
                .map(OrganizationResponseDTO::getCategoryId)
                .distinct()
                .collect(Collectors.toList());

        List<OrgCategory> categories = orgCategoryService.listByIds(categoryIds);
        Map<Long, String> categoryMap = categories.stream()
                .collect(Collectors.toMap(OrgCategory::getId, OrgCategory::getName));

        dtoList.forEach(dto -> dto.setCategoryName(categoryMap.getOrDefault(dto.getCategoryId(), "")));
    }

    /**
     * 校验机构名称唯一
     */
    private void validateNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<Organization> wrapper = new LambdaQueryWrapper<Organization>()
                .eq(Organization::getName, name);
        if (excludeId != null) {
            wrapper.ne(Organization::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("机构名称已存在");
        }
    }
}
