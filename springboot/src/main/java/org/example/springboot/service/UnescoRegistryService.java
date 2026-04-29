package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.UnescoRegistryCreateDTO;
import org.example.springboot.dto.command.UnescoRegistryUpdateDTO;
import org.example.springboot.dto.response.UnescoRegistryResponseDTO;
import org.example.springboot.entity.ContractingState;
import org.example.springboot.entity.RegistryType;
import org.example.springboot.entity.UnescoRegistry;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.UnescoRegistryMapper;
import org.example.springboot.service.convert.UnescoRegistryConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 联合国教科文组织非遗名录服务类
 * @author system
 */
@Slf4j
@Service
public class UnescoRegistryService extends ServiceImpl<UnescoRegistryMapper, UnescoRegistry> {

    @Resource
    private ContractingStateService contractingStateService;

    @Resource
    private RegistryTypeService registryTypeService;

    /**
     * 分页查询名录列表
     */
    public Page<UnescoRegistryResponseDTO> getPage(Long current, Long size, Integer declarationMethod,
            Integer inscriptionYear, Long declaringCountryId, Long typeId, String keyword, Integer status) {
        log.info("分页查询非遗名录列表，页码: {}, 大小: {}", current, size);
        Page<UnescoRegistry> page = new Page<>(current, size);
        LambdaQueryWrapper<UnescoRegistry> wrapper = new LambdaQueryWrapper<>();
        if (declarationMethod != null) {
            wrapper.eq(UnescoRegistry::getDeclarationMethod, declarationMethod);
        }
        if (inscriptionYear != null) {
            wrapper.eq(UnescoRegistry::getInscriptionYear, inscriptionYear);
        }
        if (declaringCountryId != null) {
            wrapper.eq(UnescoRegistry::getDeclaringCountryId, declaringCountryId);
        }
        if (typeId != null) {
            wrapper.eq(UnescoRegistry::getTypeId, typeId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(UnescoRegistry::getName, keyword.trim());
        }
        if (status != null) {
            wrapper.eq(UnescoRegistry::getStatus, status);
        }
        wrapper.orderByDesc(UnescoRegistry::getInscriptionYear).orderByDesc(UnescoRegistry::getId);
        Page<UnescoRegistry> entityPage = page(page, wrapper);
        List<UnescoRegistryResponseDTO> dtoList = UnescoRegistryConvert.toResponseDTOList(entityPage.getRecords());
        fillRelationNames(dtoList);
        Page<UnescoRegistryResponseDTO> result = new Page<>();
        result.setCurrent(entityPage.getCurrent());
        result.setSize(entityPage.getSize());
        result.setTotal(entityPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }

    /**
     * 前台分页查询（仅启用的）
     */
    public Page<UnescoRegistryResponseDTO> getFrontPage(Long current, Long size, Integer declarationMethod,
            Integer inscriptionYear, Long declaringCountryId, Long typeId, String keyword) {
        return getPage(current, size, declarationMethod, inscriptionYear, declaringCountryId, typeId, keyword, 1);
    }

    /**
     * 获取统计数据
     */
    public Map<String, Object> getStatistics() {
        log.info("获取非遗名录统计数据");
        Map<String, Object> stats = new HashMap<>();
        // 缔约国数量
        long stateCount = contractingStateService.count(new LambdaQueryWrapper<ContractingState>()
                .eq(ContractingState::getStatus, 1));
        stats.put("stateCount", stateCount);
        // 名册目录类型数量
        long typeCount = registryTypeService.count(new LambdaQueryWrapper<RegistryType>()
                .eq(RegistryType::getStatus, 1));
        stats.put("typeCount", typeCount);
        // 项目数量
        long projectCount = count(new LambdaQueryWrapper<UnescoRegistry>()
                .eq(UnescoRegistry::getStatus, 1));
        stats.put("projectCount", projectCount);
        return stats;
    }

    /**
     * 获取所有列入年份列表（去重排序）
     */
    public List<Integer> getInscriptionYears() {
        List<UnescoRegistry> list = list(new LambdaQueryWrapper<UnescoRegistry>()
                .eq(UnescoRegistry::getStatus, 1)
                .select(UnescoRegistry::getInscriptionYear)
                .groupBy(UnescoRegistry::getInscriptionYear)
                .orderByAsc(UnescoRegistry::getInscriptionYear));
        return list.stream().map(UnescoRegistry::getInscriptionYear).collect(Collectors.toList());
    }
    /**
     * 获取名录详情
     */
    public UnescoRegistryResponseDTO getDetail(Long id) {
        log.info("获取非遗名录详情，ID: {}", id);
        UnescoRegistry entity = getById(id);
        if (entity == null) {
            throw new BusinessException("名录不存在");
        }
        UnescoRegistryResponseDTO dto = UnescoRegistryConvert.toResponseDTO(entity);
        fillRelationNames(List.of(dto));
        return dto;
    }

    /**
     * 获取同一年份入选项目（排除当前项目）
     */
    public List<UnescoRegistryResponseDTO> getSameYearItems(Long id, Integer inscriptionYear, int limit) {
        log.info("获取同一年份入选项目，年份: {}, 排除ID: {}", inscriptionYear, id);
        LambdaQueryWrapper<UnescoRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UnescoRegistry::getStatus, 1)
               .eq(UnescoRegistry::getInscriptionYear, inscriptionYear)
               .ne(UnescoRegistry::getId, id)
               .orderByDesc(UnescoRegistry::getId)
               .last("LIMIT " + limit);
        List<UnescoRegistry> list = list(wrapper);
        List<UnescoRegistryResponseDTO> dtoList = UnescoRegistryConvert.toResponseDTOList(list);
        fillRelationNames(dtoList);
        return dtoList;
    }

    /**
     * 获取中国缔约国ID
     */
    private Long getChinaStateId() {
        ContractingState china = contractingStateService.getOne(
                new LambdaQueryWrapper<ContractingState>().eq(ContractingState::getName, "中国").last("LIMIT 1"));
        return china != null ? china.getId() : null;
    }

    /**
     * 获取中国入选项目（按年份分组）
     */
    public Map<String, Object> getChinaRegistryByYear() {
        Long chinaId = getChinaStateId();
        if (chinaId == null) return Map.of("years", List.of(), "items", Map.of());
        List<UnescoRegistry> all = list(new LambdaQueryWrapper<UnescoRegistry>()
                .eq(UnescoRegistry::getStatus, 1)
                .eq(UnescoRegistry::getDeclaringCountryId, chinaId)
                .orderByAsc(UnescoRegistry::getInscriptionYear)
                .orderByAsc(UnescoRegistry::getId));
        List<UnescoRegistryResponseDTO> dtoList = UnescoRegistryConvert.toResponseDTOList(all);
        fillRelationNames(dtoList);
        // 按年份分组
        Map<Integer, List<UnescoRegistryResponseDTO>> grouped = dtoList.stream()
                .collect(Collectors.groupingBy(UnescoRegistryResponseDTO::getInscriptionYear,
                        java.util.TreeMap::new, Collectors.toList()));
        List<Integer> years = new ArrayList<>(grouped.keySet());
        Map<String, Object> result = new HashMap<>();
        result.put("years", years);
        result.put("items", grouped);
        result.put("total", dtoList.size());
        return result;
    }


    /**
     * 创建名录
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(UnescoRegistryCreateDTO dto) {
        log.info("创建非遗名录，名称: {}", dto.getName());
        UnescoRegistry entity = UnescoRegistryConvert.toEntity(dto);
        save(entity);
        log.info("创建非遗名录成功，ID: {}", entity.getId());
    }

    /**
     * 更新名录
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(UnescoRegistryUpdateDTO dto) {
        log.info("更新非遗名录，ID: {}", dto.getId());
        UnescoRegistry existing = getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("名录不存在");
        }
        UnescoRegistry entity = UnescoRegistryConvert.toEntity(dto);
        updateById(entity);
        log.info("更新非遗名录成功");
    }

    /**
     * 删除名录
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除非遗名录，ID: {}", id);
        UnescoRegistry entity = getById(id);
        if (entity == null) {
            throw new BusinessException("名录不存在");
        }
        removeById(id);
        log.info("删除非遗名录成功");
    }

    /**
     * 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        log.info("更新非遗名录状态，ID: {}, 状态: {}", id, status);
        UnescoRegistry entity = getById(id);
        if (entity == null) {
            throw new BusinessException("名录不存在");
        }
        entity.setStatus(status);
        updateById(entity);
    }

    /**
     * 填充关联名称
     */
    private void fillRelationNames(List<UnescoRegistryResponseDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) return;
        // 填充缔约国名称
        List<Long> countryIds = dtoList.stream()
                .map(UnescoRegistryResponseDTO::getDeclaringCountryId)
                .filter(id -> id != null)
                .distinct().collect(Collectors.toList());
        if (!countryIds.isEmpty()) {
            List<ContractingState> states = contractingStateService.listByIds(countryIds);
            Map<Long, String> stateMap = states.stream()
                    .collect(Collectors.toMap(ContractingState::getId, ContractingState::getName));
            dtoList.forEach(dto -> {
                if (dto.getDeclaringCountryId() != null) {
                    dto.setDeclaringCountryName(stateMap.getOrDefault(dto.getDeclaringCountryId(), ""));
                }
            });
        }
        // 填充类型名称
        List<Long> typeIds = dtoList.stream()
                .map(UnescoRegistryResponseDTO::getTypeId)
                .filter(id -> id != null)
                .distinct().collect(Collectors.toList());
        if (!typeIds.isEmpty()) {
            List<RegistryType> types = registryTypeService.listByIds(typeIds);
            Map<Long, String> typeMap = types.stream()
                    .collect(Collectors.toMap(RegistryType::getId, RegistryType::getName));
            dtoList.forEach(dto -> {
                if (dto.getTypeId() != null) {
                    dto.setTypeName(typeMap.getOrDefault(dto.getTypeId(), ""));
                }
            });
        }
    }
}
