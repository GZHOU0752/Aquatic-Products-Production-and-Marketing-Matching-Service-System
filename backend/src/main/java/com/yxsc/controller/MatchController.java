package com.yxsc.controller;

import com.yxsc.common.Result;
import com.yxsc.entity.MatchRecord;
import com.yxsc.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "智能匹配接口")
@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @Operation(summary = "为供应信息智能匹配需求")
    @GetMapping("/supply/{supplyId}")
    public Result<List<MatchRecord>> matchSupply(@PathVariable Long supplyId) {
        return Result.ok(matchService.matchForSupply(supplyId));
    }

    @Operation(summary = "为需求信息智能匹配供应")
    @GetMapping("/demand/{demandId}")
    public Result<List<MatchRecord>> matchDemand(@PathVariable Long demandId) {
        return Result.ok(matchService.matchForDemand(demandId));
    }

    @Operation(summary = "获取供应的匹配记录")
    @GetMapping("/supply/{supplyId}/records")
    public Result<List<MatchRecord>> supplyMatches(@PathVariable Long supplyId) {
        return Result.ok(matchService.getSupplyMatches(supplyId));
    }

    @Operation(summary = "获取需求的匹配记录")
    @GetMapping("/demand/{demandId}/records")
    public Result<List<MatchRecord>> demandMatches(@PathVariable Long demandId) {
        return Result.ok(matchService.getDemandMatches(demandId));
    }

    @Operation(summary = "标记匹配记录为已查看")
    @PutMapping("/{matchId}/view")
    public Result<Void> markViewed(@PathVariable Long matchId, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        matchService.markViewed(matchId, userId);
        return Result.ok();
    }

    @Operation(summary = "标记为已联系")
    @PutMapping("/{matchId}/contact")
    public Result<Void> markContacted(@PathVariable Long matchId, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        matchService.markContacted(matchId, userId);
        return Result.ok();
    }

    @Operation(summary = "获取当前用户的推荐匹配")
    @GetMapping("/recommend")
    public Result<List<MatchRecord>> recommend(
            @RequestParam(defaultValue = "6") int limit,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.ok(matchService.getRecommendations(userId, limit));
    }

    @Operation(summary = "一键匹配用户所有供需")
    @GetMapping("/my-all")
    public Result<List<MatchRecord>> matchAll(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.ok(matchService.matchAllForUser(userId));
    }
}
