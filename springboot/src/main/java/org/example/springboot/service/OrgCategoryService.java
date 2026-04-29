package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.OrgCategoryCreateDTO;
import org.example.springboot.dto.command.OrgCategoryUpdateDTO;
import org.example.springboot.dto.response.OrgCategoryResponseDTO;
import org.example.springboot.entity.OrgCategory;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.OrgCategoryMapper;
import org.example.springboot.service.convert.OrgCategoryConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 机构分类服务类
 * @author system
 */
@Slf4j
@Service
public class OrgCategoryService extends ServiceImpl<OrgCategoryMapper, OrgCategory> {

    /**
     * 获取树形结构的分类列表
     */
    public List<OrgCategoryResponseDTO> getCategoryTree() {
        log.info("获取机构分类树形列表");
        List<OrgCategory> allCategories = list(new LambdaQueryWrapper<OrgCategory>()
                .orderByAsc(OrgCategory::getSort)
                .orderByAsc(OrgCategory::getId));

        List<OrgCategoryResponseDTO> allDTOs = OrgCategoryConvert.toResponseDTOList(allCategories);

        // 构建树形结构
        Map<Long, List<OrgCategoryResponseDTO>> childrenMap = allDTOs.stream()
                .filter(dto -> dto.getParentId() != null)
                .collect(Collectors.groupingBy(OrgCategoryResponseDTO::getParentId));

        List<OrgCategoryResponseDTO> tree = allDTOs.stream()
                .filter(dto -> dto.getParentId() == null)
                .peek(parent -> parent.setChildren(childrenMap.getOrDefault(parent.getId(), new ArrayList<>())))
                .collect(Collectors.toList());

        log.info("获取机构分类树形列表完成，共{}个一级分类", tree.size());
        return tree;
    }

    /**
     * 获取所有分类列表（平铺）
     */
    public List<OrgCategoryResponseDTO> getAllCategories() {
        log.info("获取所有机构分类列表");
        List<OrgCategory> categories = list(new LambdaQueryWrapper<OrgCategory>()
                .orderByAsc(OrgCategory::getSort)
                .orderByAsc(OrgCategory::getId));
        return OrgCategoryConvert.toResponseDTOList(categories);
    }

    /**
     * 根据ID获取分类详情
     */
    public OrgCategoryResponseDTO getCategoryById(Long id) {
        log.info("获取机构分类详情，ID: {}", id);
        OrgCategory category = getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return OrgCategoryConvert.toResponseDTO(category);
    }

    /**
     * 创建分类
     */
    @Transactional(rollbackFor = Exception.class)
    public void createCategory(OrgCategoryCreateDTO dto) {
        log.info("创建机构分类，名称: {}", dto.getName());

        // 如果指定了父分类，校验父分类存在且为一级分类
        if (dto.getParentId() != null) {
            OrgCategory parent = getById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
            if (parent.getParentId() != null) {
                throw new BusinessException("仅支持两级分类，不能在二级分类下创建子分类");
            }
        }

        // 验证同级名称唯一
        validateNameUnique(dto.getName(), dto.getParentId(), null);

        OrgCategory category = OrgCategoryConvert.toEntity(dto);
        save(category);
        log.info("创建机构分类成功，ID: {}", category.getId());
    }

    /**
     * 更新分类
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(OrgCategoryUpdateDTO dto) {
        log.info("更新机构分类，ID: {}", dto.getId());

        OrgCategory existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }

        // 验证同级名称唯一
        Long parentId = dto.getParentId() != null ? dto.getParentId() : existing.getParentId();
        validateNameUnique(dto.getName(), parentId, dto.getId());

        OrgCategory category = OrgCategoryConvert.toEntity(dto);
        updateById(category);
        log.info("更新机构分类成功");
    }

    /**
     * 删除分类
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        log.info("删除机构分类，ID: {}", id);

        OrgCategory category = getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 如果是一级分类，检查是否有子分类
        if (category.getParentId() == null) {
            long childCount = count(new LambdaQueryWrapper<OrgCategory>()
                    .eq(OrgCategory::getParentId, id));
            if (childCount > 0) {
                throw new BusinessException("该分类下存在子分类，无法删除");
            }
        }

        removeById(id);
        log.info("删除机构分类成功");
    }

    /**
     * 更新分类状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCategoryStatus(Long id, Integer status) {
        log.info("更新机构分类状态，ID: {}, 状态: {}", id, status);

        OrgCategory category = getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        category.setStatus(status);
        updateById(category);
        log.info("更新机构分类状态成功");
    }

    /**
     * 验证同级分类名称唯一性
     */
    private void validateNameUnique(String name, Long parentId, Long excludeId) {
        LambdaQueryWrapper<OrgCategory> wrapper = new LambdaQueryWrapper<OrgCategory>()
                .eq(OrgCategory::getName, name);

        if (parentId != null) {
            wrapper.eq(OrgCategory::getParentId, parentId);
        } else {
            wrapper.isNull(OrgCategory::getParentId);
        }

        if (excludeId != null) {
            wrapper.ne(OrgCategory::getId, excludeId);
        }

        if (count(wrapper) > 0) {
            throw new BusinessException("同级分类名称已存在");
        }
    }
}
