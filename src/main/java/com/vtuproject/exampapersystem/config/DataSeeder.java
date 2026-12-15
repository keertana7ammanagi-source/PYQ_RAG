package com.vtuproject.exampapersystem.config;

import com.vtuproject.exampapersystem.model.Branch;
import com.vtuproject.exampapersystem.model.Semester;
import com.vtuproject.exampapersystem.model.VtuScheme;
import com.vtuproject.exampapersystem.repository.BranchRepository;
import com.vtuproject.exampapersystem.repository.SemesterRepository;
import com.vtuproject.exampapersystem.repository.VtuSchemeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final VtuSchemeRepository schemeRepository;
    private final BranchRepository branchRepository;
    private final SemesterRepository semesterRepository;

    public DataSeeder(VtuSchemeRepository schemeRepository,
                      BranchRepository branchRepository,
                      SemesterRepository semesterRepository) {
        this.schemeRepository = schemeRepository;
        this.branchRepository = branchRepository;
        this.semesterRepository = semesterRepository;
    }

    @Override
    public void run(String... args) {
        if (schemeRepository.count() == 0) {
            for (String name : new String[]{"2018", "2021", "2022"}) {
                VtuScheme scheme = new VtuScheme();
                scheme.setName(name);
                schemeRepository.save(scheme);
            }
        }

        if (branchRepository.count() == 0) {
            String[][] branches = {
                {"CSE", "Computer Science and Engineering"},
                {"ISE", "Information Science and Engineering"},
                {"ECE", "Electronics and Communication Engineering"},
                {"EEE", "Electrical and Electronics Engineering"},
                {"ME",  "Mechanical Engineering"},
                {"CIV", "Civil Engineering"}
            };
            for (String[] b : branches) {
                Branch branch = new Branch();
                branch.setCode(b[0]);
                branch.setName(b[1]);
                branchRepository.save(branch);
            }
        }

        if (semesterRepository.count() == 0) {
            for (int i = 1; i <= 8; i++) {
                Semester semester = new Semester();
                semester.setSemesterNumber(i);
                semesterRepository.save(semester);
            }
        }

        System.out.println("Academic data check complete.");
    }
}