package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.learnpath.common.BusinessException;
import com.learnpath.common.Result;
import com.learnpath.dao.RecommendationRecordDao;
import com.learnpath.dao.SubmissionDao;
import com.learnpath.dto.QuestionVO;
import com.learnpath.dto.QuizDetailVO;
import com.learnpath.dto.QuizResultVO;
import com.learnpath.dto.QuizSubmitRequest;
import com.learnpath.dto.RecommendationVO;
import com.learnpath.entity.AnswerRecord;
import com.learnpath.entity.KnowledgeMastery;
import com.learnpath.entity.Question;
import com.learnpath.entity.Quiz;
import com.learnpath.entity.QuizQuestion;
import com.learnpath.entity.RecommendationRecord;
import com.learnpath.entity.StudyRecord;
import com.learnpath.service.QuestionService;
import com.learnpath.service.QuizQuestionService;
import com.learnpath.service.QuizService;
import com.learnpath.service.StudyService;
import com.learnpath.util.UserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端学习接口：学习记录、答题判分、掌握度、学习路径、薄弱点诊断、练习卷、推荐。
 */
@RestController
@RequestMapping("/study")
public class StudyController {

    @Resource
    private StudyService studyService;

    @Resource
    private QuestionService questionService;

    @Resource
    private QuizService quizService;

    @Resource
    private QuizQuestionService quizQuestionService;

    @Resource
    private RecommendationRecordDao recommendationRecordDao;

    @Resource
    private SubmissionDao submissionDao;

    private Long requireUserId() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }

    @PostMapping("/record/save")
    public Result saveRecord(@RequestBody StudyRecord record) {
        record.setUserId(requireUserId());
        studyService.saveRecord(record);
        return Result.success();
    }

    /**
     * 单题作答：courseId 可选（缺省取题目的 course_id），服务端判分。
     */
    @PostMapping("/answer/submit")
    public Result submitAnswer(@RequestBody Map<String, Object> params) {
        Long userId = requireUserId();
        Long questionId = params.get("questionId") == null ? null : Long.valueOf(params.get("questionId").toString());
        if (questionId == null) {
            throw new BusinessException("参数错误");
        }
        Long courseId = params.get("courseId") == null ? null : Long.valueOf(params.get("courseId").toString());
        String userAnswer = params.get("userAnswer") == null ? "" : params.get("userAnswer").toString();
        Integer duration = params.get("durationSeconds") == null ? 0
                : Integer.valueOf(params.get("durationSeconds").toString());
        return Result.success(studyService.submitAnswer(userId, courseId, questionId, userAnswer, duration));
    }

    @GetMapping("/my/record")
    public Result myRecord(@RequestParam(required = false) Long courseId) {
        return Result.success(studyService.getUserRecords(requireUserId(), courseId));
    }

    @GetMapping("/my/mastery")
    public Result myMastery(@RequestParam(required = false) Long courseId) {
        return Result.success(studyService.getUserMastery(requireUserId(), courseId));
    }

    @GetMapping("/my/path")
    public Result myPath(@RequestParam(required = false) Long courseId) {
        return Result.success(studyService.recommendPath(requireUserId(), courseId));
    }

    @GetMapping("/my/diagnosis")
    public Result myDiagnosis(@RequestParam(required = false) Long courseId) {
        return Result.success(studyService.diagnosis(requireUserId(), courseId));
    }

    @GetMapping("/my/answer")
    public Result myAnswerRecords() {
        List<AnswerRecord> records = studyService.getUserAnswerRecords(requireUserId());
        return Result.success(records);
    }

    /**
     * 推荐列表（与学习路径同源，返回可解释理由）
     */
    @GetMapping("/recommendations")
    public Result recommendations(@RequestParam(required = false) Long courseId) {
        return Result.success(studyService.recommendPath(requireUserId(), courseId));
    }

    /**
     * 忽略一条推荐
     */
    @PostMapping("/recommendations/{id}/ignore")
    public Result ignoreRecommendation(@PathVariable Long id) {
        Long userId = requireUserId();
        RecommendationRecord record = recommendationRecordDao.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BusinessException("推荐记录不存在");
        }
        record.setIgnored(1);
        recommendationRecordDao.updateById(record);
        return Result.success();
    }

    /**
     * 练习卷详情：学生端不返回标准答案与分析
     */
    @GetMapping("/quiz/{id}")
    public Result quizDetail(@PathVariable Long id) {
        requireUserId();
        Quiz quiz = quizService.getById(id);
        if (quiz == null) {
            throw new BusinessException("练习卷不存在");
        }
        QuizDetailVO vo = new QuizDetailVO();
        vo.setId(quiz.getId());
        vo.setCourseId(quiz.getCourseId());
        vo.setTitle(quiz.getTitle());
        vo.setDescription(quiz.getDescription());
        vo.setTotalScore(quiz.getTotalScore());
        vo.setDurationMinutes(quiz.getDurationMinutes());
        List<QuestionVO> questions = new ArrayList<>();
        List<QuizQuestion> links = quizQuestionService.list(
                new LambdaQueryWrapper<QuizQuestion>().eq(QuizQuestion::getQuizId, id)
                        .orderByAsc(QuizQuestion::getSort));
        for (QuizQuestion link : links) {
            Question question = questionService.getById(link.getQuestionId());
            if (question != null) {
                questions.add(QuestionVO.of(question));
            }
        }
        vo.setQuestions(questions);
        vo.setQuestionCount(questions.size());
        return Result.success(vo);
    }

    /**
     * 提交练习卷：服务端判分，返回成绩与逐题对错，不含答案。
     */
    @PostMapping("/quiz/submit/{id}")
    public Result submitQuiz(@PathVariable Long id, @RequestBody QuizSubmitRequest request) {
        Long userId = requireUserId();
        Quiz quiz = quizService.getById(id);
        if (quiz == null) {
            throw new BusinessException("练习卷不存在");
        }
        List<QuizQuestion> links = quizQuestionService.list(
                new LambdaQueryWrapper<QuizQuestion>().eq(QuizQuestion::getQuizId, id)
                        .orderByAsc(QuizQuestion::getSort));
        if (links.isEmpty()) {
            throw new BusinessException("练习卷暂无题目");
        }
        Map<Long, String> answers = request.getAnswers() == null ? new HashMap<>() : request.getAnswers();
        int correctCount = 0;
        List<Map<String, Object>> details = new ArrayList<>();
        for (QuizQuestion link : links) {
            Question question = questionService.getById(link.getQuestionId());
            if (question == null) {
                continue;
            }
            String submitted = answers.getOrDefault(question.getId(), "");
            String standard = question.getAnswer() == null ? "" : question.getAnswer().trim();
            boolean correct = !standard.isEmpty() && standard.equalsIgnoreCase(submitted == null ? "" : submitted.trim());
            if (correct) {
                correctCount++;
            }
            studyService.submitAnswer(userId, quiz.getCourseId(), question.getId(), submitted, 0);
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("questionId", question.getId());
            detail.put("correct", correct);
            detail.put("userAnswer", submitted);
            details.add(detail);
        }
        int score = (int) Math.round(correctCount * 100.0 / links.size());

        com.learnpath.entity.Submission submission = new com.learnpath.entity.Submission();
        submission.setQuizId(id);
        submission.setUserId(userId);
        submission.setCourseId(quiz.getCourseId());
        submission.setScore(score);
        submission.setTotalScore(100);
        submission.setDurationSeconds(request.getDurationSeconds() == null ? 0 : request.getDurationSeconds());
        submission.setGradeTime(LocalDateTime.now());
        submissionDao.insert(submission);
        return Result.success(buildQuizResult(submission, details));
    }

    private QuizResultVO buildQuizResult(com.learnpath.entity.Submission submission, List<Map<String, Object>> details) {
        QuizResultVO vo = new QuizResultVO();
        vo.setSubmissionId(submission.getId());
        vo.setScore(submission.getScore());
        vo.setTotalScore(submission.getTotalScore());
        vo.setGradeTime(submission.getGradeTime());
        vo.setDurationSeconds(submission.getDurationSeconds());
        vo.setDetails(details);
        return vo;
    }
}
