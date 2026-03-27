package com.resume.optimizer;

import org.apache.tika.Tika;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ResumeController {


    @PostMapping("/analyze")
    public ATSResponse analyzeResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jd") String jd) {

        try {

            // 1️⃣ Extract Resume Text
            Tika tika = new Tika();
            String resumeText = tika.parseToString(file.getInputStream());

            // Convert both to lowercase
            resumeText = resumeText.toLowerCase();
            jd = jd.toLowerCase();

            Set<String> stopWords = Set.of(
                    "with", "and", "the", "for", "are", "you", "your",
                    "looking", "experience", "have", "has", "this",
                    "that", "will", "who", "our", "from"
            );


            // 2️⃣ Split JD into keywords
            String[] jdWords = jd.split("\\W+");

            int matchCount = 0;
            Set<String> matchedKeywords = new HashSet<>();
            Set<String> missingKeywords = new HashSet<>();

            for (String word : jdWords) {

                // Ignore very small words like "and", "for", etc.
                if (word.length() <= 3) continue;
                if (stopWords.contains(word)) continue;

                if (resumeText.contains(word)) {
                    matchedKeywords.add(word);
                }
                else {
                    missingKeywords.add(word);
                }

            }
            matchCount = matchedKeywords.size();

            // 3️⃣ Calculate ATS Score
            int totalKeywords = matchedKeywords.size() + missingKeywords.size();

            int score = 0;
            if (totalKeywords > 0) {
                score = (int) (((double) matchCount / totalKeywords) * 100);

            }
            //String aiRewrite = aiService.rewriteResume(resumeText, jd);

            // 4️⃣ Build Response



            return new ATSResponse(score, matchedKeywords, missingKeywords);

        } catch (Exception e) {
            e.printStackTrace();
            return new ATSResponse(0, Set.of(), Set.of());
        }
    }
}