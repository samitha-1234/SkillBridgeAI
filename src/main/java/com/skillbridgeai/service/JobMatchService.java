package com.skillbridgeai.service;

import org.springframework.stereotype.Service;

@Service
public class JobMatchService {


    public int calculateMatch(String studentSkills) {


        String[] requiredSkills = {
                "Java",
                "Spring Boot",
                "SQL"
        };


        int match = 0;


        for(String skill : requiredSkills){

            if(studentSkills.contains(skill)){
                match++;
            }

        }


        return (match * 100) / requiredSkills.length;

    }

}