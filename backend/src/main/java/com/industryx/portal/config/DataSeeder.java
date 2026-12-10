package com.industryx.portal.config;

import com.industryx.portal.entity.*;
import com.industryx.portal.enums.AssessmentCategory;
import com.industryx.portal.enums.OpportunityType;
import com.industryx.portal.enums.RoleName;
import com.industryx.portal.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final SkillRepository skillRepo;
    private final AssessmentRepository assessmentRepo;
    private final CompanyProfileRepository companyRepo;
    private final JobOpeningRepository jobRepo;
    private final LearningProgramRepository programRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedSkills();
        seedDefaultUsers();
        seedAssessments();
        seedCompanyAndJobs();
        seedLearningPrograms();
        log.info("Data seeding completed.");
    }

    private void seedRoles() {
        for (RoleName name : RoleName.values()) {
            roleRepo.findByName(name).orElseGet(() -> {
                Role role = Role.builder().name(name).description(name.name()).build();
                return roleRepo.save(role);
            });
        }
        log.info("Roles seeded.");
    }

    private void seedSkills() {
        if (skillRepo.count() > 0) return;
        String[][] skills = {
            {"Java", "Programming"}, {"Python", "Programming"}, {"JavaScript", "Programming"},
            {"React", "Frontend"}, {"Angular", "Frontend"}, {"Spring Boot", "Backend"},
            {"Node.js", "Backend"}, {"MySQL", "Database"}, {"MongoDB", "Database"},
            {"PostgreSQL", "Database"}, {"AWS", "Cloud"}, {"Azure", "Cloud"},
            {"Machine Learning", "AI/ML"}, {"Deep Learning", "AI/ML"}, {"Data Science", "AI/ML"},
            {"Docker", "DevOps"}, {"Kubernetes", "DevOps"}, {"Git", "Tools"},
            {"Linux", "Tools"}, {"REST APIs", "Backend"}, {"GraphQL", "Backend"},
            {"TypeScript", "Programming"}, {"C++", "Programming"}, {"Data Structures", "CS Fundamentals"},
            {"Algorithms", "CS Fundamentals"}, {"System Design", "Architecture"},
            {"Communication", "Soft Skills"}, {"Leadership", "Soft Skills"}, {"Teamwork", "Soft Skills"},
            {"Problem Solving", "Soft Skills"}
        };
        for (String[] s : skills) {
            skillRepo.save(Skill.builder().name(s[0]).category(s[1]).active(true).isVerified(true).build());
        }
        log.info("Skills seeded: {}", skills.length);
    }

    private void seedDefaultUsers() {
        if (userRepo.count() > 0) return;

        // Admin
        createUser("Admin User", "admin@portal.com", "Admin@123", RoleName.ROLE_ADMIN);
        // Student
        createUser("Priya Sharma", "student@portal.com", "Student@123", RoleName.ROLE_STUDENT);
        // Industry
        createUser("TechCorp HR", "industry@portal.com", "Industry@123", RoleName.ROLE_INDUSTRY);
        // Academician
        createUser("Dr. Kumar", "faculty@portal.com", "Faculty@123", RoleName.ROLE_ACADEMICIAN);
        // Institution
        createUser("IIT Delhi Admin", "institution@portal.com", "Inst@123", RoleName.ROLE_INSTITUTION);

        log.info("Default users seeded.");
    }

    private void createUser(String name, String email, String password, RoleName roleName) {
        Role role = roleRepo.findByName(roleName).orElseThrow();
        User user = User.builder()
            .fullName(name)
            .email(email)
            .password(passwordEncoder.encode(password))
            .enabled(true)
            .emailVerified(true)
            .roles(Set.of(role))
            .build();
        userRepo.save(user);
    }

    private void seedAssessments() {
        if (assessmentRepo.count() > 0) return;

        // Java Assessment
        Assessment javaAssessment = Assessment.builder()
            .title("Java Programming Fundamentals")
            .category(AssessmentCategory.TECHNICAL)
            .description("Test your Java programming knowledge")
            .durationMinutes(30)
            .passingScore(60)
            .maxScore(100)
            .active(true)
            .build();

        List<Question> questions = new ArrayList<>();
        String[][] javaQA = {
            {"What is JVM?", "Java Virtual Machine", "Java Variable Method", "Java Void Method", "Java Version Manager", "0"},
            {"Which keyword is used to inherit a class in Java?", "implements", "extends", "inherits", "super", "1"},
            {"What is the default value of an int in Java?", "null", "undefined", "0", "1", "2"},
            {"Which of these is not a Java access modifier?", "public", "private", "protected", "friendly", "3"},
            {"What does OOP stand for?", "Object Oriented Programming", "Object Operator Programming", "Open Oriented Program", "Open Object Program", "0"}
        };

        for (String[] qa : javaQA) {
            Question q = Question.builder()
                .assessment(javaAssessment)
                .questionText(qa[0])
                .marks(20)
                .difficulty("MEDIUM")
                .correctOptionIndex(Integer.parseInt(qa[5]))
                .build();
            List<Answer> opts = new ArrayList<>();
            for (int i = 1; i <= 4; i++) {
                opts.add(Answer.builder().question(q).optionText(qa[i])
                    .optionIndex(i - 1).isCorrect(i - 1 == Integer.parseInt(qa[5])).build());
            }
            q.setOptions(opts);
            questions.add(q);
        }
        javaAssessment.setQuestions(questions);
        javaAssessment.setTotalQuestions(questions.size());
        assessmentRepo.save(javaAssessment);

        // Aptitude Assessment
        Assessment aptitude = Assessment.builder()
            .title("Quantitative Aptitude")
            .category(AssessmentCategory.APTITUDE)
            .description("Test analytical and quantitative skills")
            .durationMinutes(20)
            .passingScore(60)
            .maxScore(100)
            .active(true)
            .build();

        List<Question> aptQuestions = new ArrayList<>();
        String[][] aptQA = {
            {"What is 15% of 200?", "25", "30", "35", "40", "1"},
            {"A train travels 300 km in 5 hours. What is the speed?", "50 km/h", "60 km/h", "55 km/h", "70 km/h", "1"},
            {"If 2x + 3 = 11, what is x?", "3", "4", "5", "6", "1"}
        };

        for (String[] qa : aptQA) {
            Question q = Question.builder()
                .assessment(aptitude).questionText(qa[0]).marks(33)
                .difficulty("EASY").correctOptionIndex(Integer.parseInt(qa[5])).build();
            List<Answer> opts = new ArrayList<>();
            for (int i = 1; i <= 4; i++) {
                opts.add(Answer.builder().question(q).optionText(qa[i])
                    .optionIndex(i - 1).isCorrect(i - 1 == Integer.parseInt(qa[5])).build());
            }
            q.setOptions(opts);
            aptQuestions.add(q);
        }
        aptitude.setQuestions(aptQuestions);
        aptitude.setTotalQuestions(aptQuestions.size());
        assessmentRepo.save(aptitude);

        log.info("Assessments seeded.");
    }

    private void seedCompanyAndJobs() {
        if (companyRepo.count() > 0) return;

        User industryUser = userRepo.findByEmail("industry@portal.com").orElseThrow();
        CompanyProfile company = CompanyProfile.builder()
            .user(industryUser)
            .companyName("TechCorp Solutions")
            .industry("Information Technology")
            .website("https://techcorp.example.com")
            .description("Leading IT solutions company")
            .headquarters("Bangalore, India")
            .companySize("1000-5000")
            .foundedYear(2005)
            .approved(true)
            .active(true)
            .build();
        company = companyRepo.save(company);

        List<Skill> skills = skillRepo.findByActiveTrue();
        Map<String, Skill> skillMap = new HashMap<>();
        skills.forEach(s -> skillMap.put(s.getName(), s));

        // Job Opening
        JobOpening job = JobOpening.builder()
            .company(company)
            .title("Software Development Engineer")
            .type(OpportunityType.JOB)
            .description("Join our engineering team to build scalable software solutions")
            .requirements("2+ years experience with Java/Spring Boot, REST APIs")
            .location("Bangalore")
            .workMode("Hybrid")
            .salaryRange("8-15 LPA")
            .openings(5)
            .applicationDeadline(LocalDate.now().plusMonths(2))
            .experienceLevel("Entry Level")
            .eligibilityCriteria("B.Tech/B.E. with 65%+")
            .minimumCgpa(6.5)
            .active(true)
            .build();

        Set<Skill> jobSkills = new HashSet<>();
        Stream.of("Java", "Spring Boot", "MySQL", "Git", "REST APIs")
            .map(skillMap::get).filter(Objects::nonNull).forEach(jobSkills::add);
        job.setRequiredSkills(jobSkills);
        jobRepo.save(job);

        // Internship
        JobOpening internship = JobOpening.builder()
            .company(company)
            .title("Frontend Developer Intern")
            .type(OpportunityType.INTERNSHIP)
            .description("6-month internship for frontend development")
            .requirements("Knowledge of React, JavaScript")
            .location("Remote")
            .workMode("Remote")
            .salaryRange("15,000-20,000/month")
            .openings(10)
            .applicationDeadline(LocalDate.now().plusMonths(1))
            .experienceLevel("Fresher")
            .minimumCgpa(6.0)
            .active(true)
            .build();

        Set<Skill> internSkills = new HashSet<>();
        Stream.of("React", "JavaScript", "TypeScript", "Git")
            .map(skillMap::get).filter(Objects::nonNull).forEach(internSkills::add);
        internship.setRequiredSkills(internSkills);
        jobRepo.save(internship);

        log.info("Company and jobs seeded.");
    }

    private void seedLearningPrograms() {
        if (programRepo.count() > 0) return;

        User industryUser = userRepo.findByEmail("industry@portal.com").orElse(null);
        CompanyProfile company = industryUser != null
            ? companyRepo.findByUserId(industryUser.getId()).orElse(null) : null;

        programRepo.save(LearningProgram.builder()
            .title("Full Stack Java Development Bootcamp")
            .programType(OpportunityType.TRAINING)
            .description("Complete full-stack development training with Java Spring Boot and React")
            .company(company)
            .duration("3 months")
            .startDate(LocalDate.now().plusDays(15))
            .endDate(LocalDate.now().plusMonths(3).plusDays(15))
            .applicationDeadline(LocalDate.now().plusDays(10))
            .maxParticipants(50)
            .mode("Online")
            .fees("Free")
            .certificateProvided(true)
            .active(true)
            .build());

        programRepo.save(LearningProgram.builder()
            .title("National Hackathon 2024")
            .programType(OpportunityType.HACKATHON)
            .description("48-hour hackathon to solve real-world industry problems")
            .company(company)
            .duration("2 days")
            .startDate(LocalDate.now().plusDays(30))
            .endDate(LocalDate.now().plusDays(32))
            .applicationDeadline(LocalDate.now().plusDays(25))
            .maxParticipants(200)
            .mode("Offline")
            .location("New Delhi")
            .fees("Free")
            .certificateProvided(true)
            .active(true)
            .build());

        log.info("Learning programs seeded.");
    }
}
