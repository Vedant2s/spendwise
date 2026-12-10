package com.spendwise.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.spendwise.dto.GoalCreationRequest;
import com.spendwise.dto.GoalCreationResponse;
import com.spendwise.dto.GoalUpdateRequest;
import com.spendwise.exception.customException.GoalNotFoundException;
import com.spendwise.exception.customException.UserNotFoundException;
import com.spendwise.model.Goal;
import com.spendwise.repository.GoalRepository;
import com.spendwise.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoalService {
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalCreationResponse create(GoalCreationRequest request, String email) {
        var user=userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException());
        var newGoal = Goal.builder()
                .currentAmount(request.currentAmount())
                .desiredDate(request.desired_date())
                .name(request.name())
                .targetAmount(request.targetAmount())
                .user(user)
                .build();
        var savedGoal=goalRepository.save(newGoal);
        return GoalCreationResponse.builder()
                .goalId(savedGoal.getGoalId())
                .currentAmount(savedGoal.getCurrentAmount())
                .desiredDate(savedGoal.getDesiredDate())
                .name(savedGoal.getName())
                .targetAmount(savedGoal.getTargetAmount())
                .build();
    }

    public List<GoalCreationResponse> getAll(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException());
        return goalRepository.findByUser(user).stream()
                .map(goal -> GoalCreationResponse.builder()
                        .goalId(goal.getGoalId())
                        .currentAmount(goal.getCurrentAmount())
                        .desiredDate(goal.getDesiredDate())
                        .name(goal.getName())
                        .targetAmount(goal.getTargetAmount())
                        .build())
                .toList();
    }

    public GoalCreationResponse getById(String email, Long goalId) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var goal = goalRepository.findByGoalIdAndUser(goalId, user)
                .orElseThrow(GoalNotFoundException::new);
        return toResponse(goal);
    }

    public GoalCreationResponse update(String email, Long goalId, GoalUpdateRequest request) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var goal = goalRepository.findByGoalIdAndUser(goalId, user)
                .orElseThrow(GoalNotFoundException::new);

        if (request.name() != null) {
            goal.setName(request.name());
        }
        if (request.targetAmount() != null) {
            goal.setTargetAmount(request.targetAmount());
        }
        if (request.currentAmount() != null) {
            goal.setCurrentAmount(request.currentAmount());
        }
        if (request.desiredDate() != null) {
            goal.setDesiredDate(request.desiredDate());
        }

        return toResponse(goalRepository.save(goal));
    }

    public void delete(String email, Long goalId) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var goal = goalRepository.findByGoalIdAndUser(goalId, user)
                .orElseThrow(GoalNotFoundException::new);
        goalRepository.delete(goal);
    }

    private GoalCreationResponse toResponse(Goal goal) {
        return GoalCreationResponse.builder()
                .goalId(goal.getGoalId())
                .currentAmount(goal.getCurrentAmount())
                .desiredDate(goal.getDesiredDate())
                .name(goal.getName())
                .targetAmount(goal.getTargetAmount())
                .build();
    }

}
