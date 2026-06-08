package com.yxsc.service;

import com.yxsc.entity.MatchRecord;
import java.util.List;

public interface MatchService {

    /**
     * 为供应信息智能匹配需求
     */
    List<MatchRecord> matchForSupply(Long supplyId);

    /**
     * 为需求信息智能匹配供应
     */
    List<MatchRecord> matchForDemand(Long demandId);

    /**
     * 获取供应的匹配记录
     */
    List<MatchRecord> getSupplyMatches(Long supplyId);

    /**
     * 获取需求的匹配记录
     */
    List<MatchRecord> getDemandMatches(Long demandId);

    /**
     * 标记匹配记录为已查看
     */
    void markViewed(Long matchId, Long userId);

    /**
     * 标记为已联系
     */
    void markContacted(Long matchId, Long userId);

    /**
     * 异步触发供应智能匹配
     */
    void asyncMatchForSupply(Long supplyId);

    /**
     * 异步触发需求智能匹配
     */
    void asyncMatchForDemand(Long demandId);

    /**
     * 获取用户的推荐匹配（基于用户所有供需的高分匹配）
     */
    List<MatchRecord> getRecommendations(Long userId, int limit);

    /**
     * 触发用户所有供需的实时匹配，返回全部匹配结果
     */
    List<MatchRecord> matchAllForUser(Long userId);
}
