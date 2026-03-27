async function analyzeResume() {

    const fileInput = document.getElementById("resumeFile");
    const jd = document.getElementById("jobDescription").value;
    const button = document.querySelector("button");

    // Basic validation
    if (!fileInput.files[0] || !jd.trim()) {
        alert("Please upload a resume and paste a job description.");
        return;
    }

    // Button loading state
    button.innerText = "Analyzing...";
    button.disabled = true;

    const formData = new FormData();
    formData.append("file", fileInput.files[0]);
    formData.append("jd", jd);

    try {
        const response = await fetch("http://localhost:8080/api/analyze", {
            method: "POST",
            body: formData
        });

        if (!response.ok) {
            throw new Error("Server error");
        }

        const data = await response.json();

        // Animate Score Meter
        animateScore(data.score);

        // Convert skills into tags
        const matchedTags = data.matched
            .map(skill => `<span class="tag matched">${skill}</span>`)
            .join("");

        const missingTags = data.missing
            .map(skill => `<span class="tag missing">${skill}</span>`)
            .join("");

        document.getElementById("details").innerHTML = `
            <h3>Matched Skills</h3>
            <div class="tag-container">${matchedTags || "None"}</div>

            <h3>Missing Skills</h3>
            <div class="tag-container">${missingTags || "None"}</div>
        `;

    } catch (error) {
        console.error(error);
        alert("Something went wrong. Check backend.");
    }

    // Restore button
    button.innerText = "Analyze Resume";
    button.disabled = false;
}


/* ===============================
   Animated Circular Score Meter
================================ */

function animateScore(score) {

    const circle = document.querySelector(".progress-ring-circle");
    const scoreText = document.getElementById("scoreText");

    const radius = circle.r.baseVal.value;
    const circumference = 2 * Math.PI * radius;

    circle.style.strokeDasharray = `${circumference}`;
    circle.style.strokeDashoffset = circumference;

    const offset = circumference - (score / 100) * circumference;

    // Smooth animation
    setTimeout(() => {
        circle.style.strokeDashoffset = offset;
    }, 100);

    // Animate number counting
    let current = 0;
    const increment = score / 40;
    const interval = setInterval(() => {
        current += increment;
        if (current >= score) {
            current = score;
            clearInterval(interval);
        }
        scoreText.innerText = Math.floor(current) + "%";
    }, 20);

    // Dynamic color based on score
    if (score >= 75) {
        circle.style.stroke = "#22c55e"; // green
    } else if (score >= 40) {
        circle.style.stroke = "#eab308"; // yellow
    } else {
        circle.style.stroke = "#ef4444"; // red
    }
}