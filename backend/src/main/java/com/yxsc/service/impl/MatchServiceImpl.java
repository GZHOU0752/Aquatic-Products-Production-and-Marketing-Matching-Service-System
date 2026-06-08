package com.yxsc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yxsc.ai.AiMatchService;
import com.yxsc.common.exception.BusinessException;
import com.yxsc.entity.*;
import com.yxsc.mapper.*;
import com.yxsc.service.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final SupplyMapper supplyMapper;
    private final DemandMapper demandMapper;
    private final MatchRecordMapper matchRecordMapper;
    private final AiMatchService aiMatchService;
    private final UserMapper userMapper;

    @Override
    public List<MatchRecord> matchForSupply(Long supplyId) {
        Supply supply = supplyMapper.selectById(supplyId);
        if (supply == null) {
            throw new BusinessException(404, "供应信息不存在");
        }

        // 查找同品类、状态正常的需求
        List<Demand> demands = demandMapper.selectList(
                new LambdaQueryWrapper<Demand>()
                        .eq(Demand::getStatus, 1)
                        .eq(Demand::getCategory, supply.getCategory()));

        List<MatchRecord> records = new ArrayList<>();
        for (Demand demand : demands) {
            BigDecimal score = calculateMatchScore(supply, demand);
            if (score.compareTo(BigDecimal.valueOf(30)) > 0) {
                MatchRecord record = createMatchRecord(supplyId, demand.getId(), score, supply, demand, "FARMER");
                if (record != null) records.add(record);
            }
        }

        records.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        return records;
    }

    @Override
    public List<MatchRecord> matchForDemand(Long demandId) {
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BusinessException(404, "需求信息不存在");
        }

        List<Supply> supplies = supplyMapper.selectList(
                new LambdaQueryWrapper<Supply>()
                        .eq(Supply::getStatus, 1)
                        .eq(Supply::getCategory, demand.getCategory()));

        List<MatchRecord> records = new ArrayList<>();
        for (Supply supply : supplies) {
            BigDecimal score = calculateMatchScore(supply, demand);
            if (score.compareTo(BigDecimal.valueOf(30)) > 0) {
                MatchRecord record = createMatchRecord(supply.getId(), demandId, score, supply, demand, "BUYER");
                if (record != null) records.add(record);
            }
        }

        records.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        return records;
    }

    @Override
    public List<MatchRecord> getSupplyMatches(Long supplyId) {
        return matchRecordMapper.selectList(
                new LambdaQueryWrapper<MatchRecord>()
                        .eq(MatchRecord::getSupplyId, supplyId)
                        .orderByDesc(MatchRecord::getMatchScore));
    }

    @Override
    public List<MatchRecord> getDemandMatches(Long demandId) {
        return matchRecordMapper.selectList(
                new LambdaQueryWrapper<MatchRecord>()
                        .eq(MatchRecord::getDemandId, demandId)
                        .orderByDesc(MatchRecord::getMatchScore));
    }

    @Override
    public void markViewed(Long matchId, Long userId) {
        MatchRecord record = matchRecordMapper.selectById(matchId);
        if (record == null) {
            throw new BusinessException(404, "匹配记录不存在");
        }
        if (record.getStatus() == 0) {
            record.setStatus(1);
            matchRecordMapper.updateById(record);
        }
    }

    @Override
    public void markContacted(Long matchId, Long userId) {
        MatchRecord record = matchRecordMapper.selectById(matchId);
        if (record == null) {
            throw new BusinessException(404, "匹配记录不存在");
        }
        record.setStatus(2);
        matchRecordMapper.updateById(record);
    }

    /**
     * 智能匹配算法：基于品类、品种、价格区间、数量匹配度计算综合评分
     */
    private BigDecimal calculateMatchScore(Supply supply, Demand demand) {
        BigDecimal score = BigDecimal.ZERO;

        // 品类匹配 (40分)
        if (supply.getCategory().equals(demand.getCategory())) {
            score = score.add(BigDecimal.valueOf(40));
        } else {
            return BigDecimal.ZERO;
        }

        // 品种匹配 (20分)
        if (supply.getVariety() != null && demand.getVariety() != null
                && supply.getVariety().contains(demand.getVariety())) {
            score = score.add(BigDecimal.valueOf(20));
        } else if (supply.getVariety() != null && demand.getVariety() != null
                && demand.getVariety().contains(supply.getVariety())) {
            score = score.add(BigDecimal.valueOf(15));
        }

        // 价格匹配 (30分)
        if (demand.getPriceMin() != null && demand.getPriceMax() != null) {
            BigDecimal supplyPrice = supply.getPrice();
            if (supplyPrice.compareTo(demand.getPriceMin()) >= 0
                    && supplyPrice.compareTo(demand.getPriceMax()) <= 0) {
                score = score.add(BigDecimal.valueOf(30));
            } else if (supplyPrice.compareTo(demand.getPriceMin().multiply(BigDecimal.valueOf(0.8))) >= 0
                    && supplyPrice.compareTo(demand.getPriceMax().multiply(BigDecimal.valueOf(1.2))) <= 0) {
                score = score.add(BigDecimal.valueOf(15));
            }
        } else {
            score = score.add(BigDecimal.valueOf(10));
        }

        // 数量匹配 (10分)
        if (supply.getQuantity().compareTo(demand.getQuantity()) >= 0) {
            score = score.add(BigDecimal.valueOf(10));
        } else if (supply.getQuantity().compareTo(demand.getQuantity().multiply(BigDecimal.valueOf(0.5))) >= 0) {
            score = score.add(BigDecimal.valueOf(5));
        }

        return score;
    }

    private MatchRecord createMatchRecord(Long supplyId, Long demandId, BigDecimal score,
                                           Supply supply, Demand demand, String userRole) {
        Long count = matchRecordMapper.selectCount(
                new LambdaQueryWrapper<MatchRecord>()
                        .eq(MatchRecord::getSupplyId, supplyId)
                        .eq(MatchRecord::getDemandId, demandId));
        if (count > 0) {
            return null;
        }

        MatchRecord record = new MatchRecord();
        record.setSupplyId(supplyId);
        record.setDemandId(demandId);
        record.setStatus(0);

        // 优先使用AI评估，失败则回退规则引擎
        AiMatchService.AiMatchResult aiResult = aiMatchService.evaluateMatch(supply, demand, userRole);
        if (aiResult != null) {
            record.setMatchScore(BigDecimal.valueOf(aiResult.getScore()));
            record.setMatchDetail(String.format("AI分析: %s | 建议: %s",
                    aiResult.getReason(), aiResult.getSuggestion()));
            log.info("AI匹配成功: supply={}, demand={}, score={}", supplyId, demandId, aiResult.getScore());
        } else {
            // 规则引擎回退
            record.setMatchScore(score);
            StringBuilder detail = new StringBuilder();
            detail.append("品类匹配: ").append(supply.getCategory()).append("; ");
            detail.append("供应品种: ").append(supply.getVariety()).append(", 单价¥").append(supply.getPrice());
            if (demand.getPriceMin() != null && demand.getPriceMax() != null) {
                detail.append("; 需求价格区间¥").append(demand.getPriceMin()).append("-¥").append(demand.getPriceMax());
            }
            detail.append("; 综合匹配度: ").append(score).append("分 (规则引擎)");
            record.setMatchDetail(detail.toString());
        }

        matchRecordMapper.insert(record);
        return record;
    }

    /**
     * 异步触发智能匹配（发布新供应/需求时调用）
     */
    @Override
    @Async
    public void asyncMatchForSupply(Long supplyId) {
        log.info("异步智能匹配: supplyId={}", supplyId);
        matchForSupply(supplyId);
    }

    @Override
    @Async
    public void asyncMatchForDemand(Long demandId) {
        log.info("异步智能匹配: demandId={}", demandId);
        matchForDemand(demandId);
    }

    @Override
    public List<MatchRecord> matchAllForUser(Long userId) {
        List<MatchRecord> allMatches = new ArrayList<>();
        User user = userMapper.selectById(userId);
        String role = user != null ? user.getRole() : "FARMER";

        if ("FARMER".equals(role)) {
            List<Supply> supplies = supplyMapper.selectList(
                    new LambdaQueryWrapper<Supply>()
                            .eq(Supply::getUserId, userId)
                            .eq(Supply::getStatus, 1));
            for (Supply s : supplies) {
                // 先清旧记录再重新匹配
                matchRecordMapper.delete(new LambdaQueryWrapper<MatchRecord>()
                        .eq(MatchRecord::getSupplyId, s.getId()));
                matchForSupply(s.getId());
                List<MatchRecord> records = getSupplyMatches(s.getId());
                for (MatchRecord r : records) {
                    r.setSupplyTitle(s.getTitle());
                    Demand d = demandMapper.selectById(r.getDemandId());
                    if (d != null) r.setDemandTitle(d.getTitle());
                }
                allMatches.addAll(records);
            }
        } else {
            List<Demand> demands = demandMapper.selectList(
                    new LambdaQueryWrapper<Demand>()
                            .eq(Demand::getUserId, userId)
                            .eq(Demand::getStatus, 1));
            for (Demand d : demands) {
                matchRecordMapper.delete(new LambdaQueryWrapper<MatchRecord>()
                        .eq(MatchRecord::getDemandId, d.getId()));
                matchForDemand(d.getId());
                List<MatchRecord> records = getDemandMatches(d.getId());
                for (MatchRecord r : records) {
                    r.setDemandTitle(d.getTitle());
                    Supply s = supplyMapper.selectById(r.getSupplyId());
                    if (s != null) r.setSupplyTitle(s.getTitle());
                }
                allMatches.addAll(records);
            }
        }

        allMatches.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        return allMatches;
    }

    @Override
    public List<MatchRecord> getRecommendations(Long userId, int limit) {
        // 获取用户所有供应
        List<Supply> supplies = supplyMapper.selectList(
                new LambdaQueryWrapper<Supply>()
                        .eq(Supply::getUserId, userId)
                        .eq(Supply::getStatus, 1));
        // 获取用户所有需求
        List<Demand> demands = demandMapper.selectList(
                new LambdaQueryWrapper<Demand>()
                        .eq(Demand::getUserId, userId)
                        .eq(Demand::getStatus, 1));

        // 收集所有匹配记录
        List<MatchRecord> allMatches = new ArrayList<>();
        for (Supply s : supplies) {
            List<MatchRecord> records = matchRecordMapper.selectList(
                    new LambdaQueryWrapper<MatchRecord>()
                            .eq(MatchRecord::getSupplyId, s.getId())
                            .orderByDesc(MatchRecord::getMatchScore)
                            .last("LIMIT 3"));
            allMatches.addAll(records);
        }
        for (Demand d : demands) {
            List<MatchRecord> records = matchRecordMapper.selectList(
                    new LambdaQueryWrapper<MatchRecord>()
                            .eq(MatchRecord::getDemandId, d.getId())
                            .orderByDesc(MatchRecord::getMatchScore)
                            .last("LIMIT 3"));
            allMatches.addAll(records);
        }

        // 按分数降序，取前limit条
        allMatches.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));
        if (allMatches.size() > limit) {
            allMatches = allMatches.subList(0, limit);
        }
        return allMatches;
    }
}
