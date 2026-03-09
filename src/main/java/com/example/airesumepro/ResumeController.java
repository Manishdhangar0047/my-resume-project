package com.example.airesumepro;

import com.example.airesumepro.service.GeminiService;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.regex.*;

@Controller
public class ResumeController {

    @Autowired private CandidateRepository repository;
    @Autowired private GeminiService geminiService;

    // --- GATEWAY & CANDIDATE ---
    @GetMapping("/") public String showPortal() { return "portal"; }
    @GetMapping("/upload") public String showUpload() { return "index"; }

    // --- INTERVIEWER BULK INTERFACE ---
    @GetMapping("/admin")
    public String showAdmin(Model model) {
        model.addAttribute("allCandidates", repository.findAllByOrderByScoreDesc());
        return "admin";
    }

    @PostMapping("/bulk-analyze")
    public String bulkAnalyze(@RequestParam("resumeFiles") MultipartFile[] files,
                              @RequestParam("jobDescription") String jd) {
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                processAndSave(file, jd);
                // COA: Clock Cycle Delay to prevent API Rate Limiting
                try { Thread.sleep(3000); } catch (InterruptedException e) {}
            }
        }
        return "redirect:/admin";
    }

    // --- UPDATED CANDIDATE ANALYZE: Score shows on UI but NOT saved to DB ---
    @PostMapping("/candidate-analyze")
    public String candidateAnalyze(@RequestParam("resumeFile") MultipartFile file,
                                   @RequestParam("jobDescription") String jd,
                                   Model model) {
        Tika tika = new Tika();
        try {
            String text = tika.parseToString(file.getInputStream());

            // AI Analysis Logic
            String aiRaw = geminiService.analyzeResume(text, jd);
            int score = 0;
            Matcher sm = Pattern.compile("(\\d{1,3})").matcher(aiRaw);
            if (sm.find()) score = Integer.parseInt(sm.group(1));

            // REMOVED repository.save() from here to keep candidate checks private.

            // Send to UI (index.html)
            model.addAttribute("candidateScore", score);
            model.addAttribute("candidateFeedback", aiRaw);
        } catch (Exception e) { e.printStackTrace(); }
        return "index";
    }

    // --- HELPER METHOD (For Interviewer Bulk Upload - Saves to DB) ---
    private void processAndSave(MultipartFile file, String jd) {
        Tika tika = new Tika();
        try {
            String text = tika.parseToString(file.getInputStream());
            String email = "Not Found", phone = "Not Found";
            Matcher em = Pattern.compile("[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+").matcher(text);
            if (em.find()) email = em.group();
            Matcher pm = Pattern.compile("\\+?\\d{10,12}").matcher(text);
            if (pm.find()) phone = pm.group();

            String aiRaw = geminiService.analyzeResume(text, jd);
            int score = 0;
            Matcher sm = Pattern.compile("(\\d{1,3})").matcher(aiRaw);
            if (sm.find()) score = Integer.parseInt(sm.group(1));

            // Interviewer's data is saved to DB
            repository.save(new CandidateRecord(file.getOriginalFilename(), email, phone, score, aiRaw, file.getBytes()));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- VIEW DETAILS & DOWNLOAD ---
    @GetMapping("/view-details")
    public String viewDetails(@RequestParam("id") Long id, Model model) {
        CandidateRecord candidate = repository.findById(id).orElseThrow();
        model.addAttribute("c", candidate);
        return "details";
    }

    @GetMapping("/download-resume/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        CandidateRecord c = repository.findById(id).orElseThrow();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + c.getName() + "_Resume.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(c.getFileData());
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam("id") Long id, @RequestParam("status") String status) {
        CandidateRecord c = repository.findById(id).orElseThrow();
        c.setStatus(status);
        repository.save(c);
        return "redirect:/admin";
    }
    // NEW: Allow candidate to download their own analysis result
    @PostMapping("/download-analysis")
    public ResponseEntity<byte[]> downloadAnalysis(@RequestParam("feedback") String feedback,
                                                   @RequestParam("score") String score) {
        String content = "RESUME ANALYSIS REPORT\n" +
                "======================\n" +
                "Match Score: " + score + "%\n\n" +
                "AI Feedback:\n" + feedback;

        byte[] data = content.getBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Analysis_Report.txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(data);
    }
}