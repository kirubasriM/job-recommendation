/**
 * Comprehensive education and technical skills datasets used for intelligent
 * profile autocomplete suggestions in CareerAI.
 */
window.CareerAISuggestions = (() => {
    const EDUCATION_OPTIONS = [
        // B.Tech
        "B.Tech Computer Science",
        "B.Tech Information Technology",
        "B.Tech Artificial Intelligence and Machine Learning",
        "B.Tech Data Science",
        "B.Tech Electronics and Communication",
        "B.Tech Mechanical Engineering",
        "B.Tech Electrical Engineering",
        "B.Tech Civil Engineering",
        "B.Tech Cyber Security",
        "B.Tech Software Engineering",
        // B.E
        "B.E Computer Science and Engineering",
        "B.E Information Science and Engineering",
        "B.E Electronics and Communication",
        "B.E Mechanical Engineering",
        "B.E Electrical and Electronics",
        "B.E Artificial Intelligence and Data Science",
        // B.Sc
        "B.Sc Computer Science",
        "B.Sc Information Technology",
        "B.Sc Data Science",
        "B.Sc Mathematics",
        "B.Sc Physics",
        "B.Sc Statistics",
        // BCA
        "BCA (Bachelor of Computer Applications)",
        "BCA Cloud Computing and Cyber Security",
        "BCA Data Science and Artificial Intelligence",
        // MCA
        "MCA (Master of Computer Applications)",
        "MCA Artificial Intelligence and Machine Learning",
        "MCA Full Stack Web Development",
        // M.Tech
        "M.Tech Computer Science",
        "M.Tech Artificial Intelligence",
        "M.Tech Data Science",
        "M.Tech Software Engineering",
        "M.Tech Information Security",
        "M.Tech Electronics and VLSI",
        // MBA
        "MBA Information Technology",
        "MBA Business Analytics",
        "MBA Product Management",
        "MBA Finance",
        "MBA Marketing",
        "MBA Operations Management",
        // M.Sc
        "M.Sc Computer Science",
        "M.Sc Data Science",
        "M.Sc Artificial Intelligence",
        "M.Sc Information Technology",
        "M.Sc Cyber Security",
        // Diploma
        "Diploma in Computer Science",
        "Diploma in Information Technology",
        "Diploma in Software Engineering",
        "Diploma in Electronics Engineering",
        "Diploma in Mechanical Engineering",
        // B.Com
        "B.Com (Bachelor of Commerce)",
        "B.Com Computer Applications",
        "B.Com Accounting and Finance",
        "B.Com Business Analytics",
        // Other
        "B.A. Economics",
        "Ph.D. in Computer Science",
        "Coding Bootcamp / Self-Taught Software Developer"
    ];

    const SKILLS_CATALOG = [
        // Programming Languages
        { name: "Java", category: "Programming Languages" },
        { name: "Python", category: "Programming Languages" },
        { name: "C", category: "Programming Languages" },
        { name: "C++", category: "Programming Languages" },
        { name: "C#", category: "Programming Languages" },
        { name: "JavaScript", category: "Programming Languages" },
        { name: "TypeScript", category: "Programming Languages" },
        { name: "PHP", category: "Programming Languages" },
        { name: "Go", category: "Programming Languages" },
        { name: "Rust", category: "Programming Languages" },
        { name: "Kotlin", category: "Programming Languages" },
        { name: "Swift", category: "Programming Languages" },
        { name: "Ruby", category: "Programming Languages" },
        { name: "R", category: "Programming Languages" },
        { name: "SQL", category: "Programming Languages" },
        { name: "Scala", category: "Programming Languages" },
        { name: "Bash / Shell Scripting", category: "Programming Languages" },
        { name: "Programming", category: "Core Foundations" },
        { name: "Problem Solving", category: "Core Foundations" },
        { name: "Data Structures & Algorithms", category: "Core Foundations" },
        { name: "Object-Oriented Programming (OOP)", category: "Core Foundations" },

        // Frontend Development
        { name: "HTML", category: "Frontend Development" },
        { name: "CSS", category: "Frontend Development" },
        { name: "React", category: "Frontend Development" },
        { name: "Angular", category: "Frontend Development" },
        { name: "Vue.js", category: "Frontend Development" },
        { name: "Next.js", category: "Frontend Development" },
        { name: "Bootstrap", category: "Frontend Development" },
        { name: "Tailwind CSS", category: "Frontend Development" },
        { name: "SASS / SCSS", category: "Frontend Development" },
        { name: "jQuery", category: "Frontend Development" },
        { name: "Redux", category: "Frontend Development" },
        { name: "Responsive Web Design", category: "Frontend Development" },

        // Backend Development
        { name: "Spring Boot", category: "Backend Development" },
        { name: "Spring Framework", category: "Backend Development" },
        { name: "Spring Security", category: "Backend Development" },
        { name: "Hibernate / JPA", category: "Backend Development" },
        { name: "Node.js", category: "Backend Development" },
        { name: "Express.js", category: "Backend Development" },
        { name: "Flask", category: "Backend Development" },
        { name: "Django", category: "Backend Development" },
        { name: "FastAPI", category: "Backend Development" },
        { name: "ASP.NET Core", category: "Backend Development" },
        { name: "Laravel", category: "Backend Development" },
        { name: "REST APIs", category: "Backend Development" },
        { name: "GraphQL", category: "Backend Development" },
        { name: "Microservices", category: "Backend Development" },
        { name: "Apache Kafka", category: "Backend Development" },

        // Databases
        { name: "MySQL", category: "Databases" },
        { name: "PostgreSQL", category: "Databases" },
        { name: "MongoDB", category: "Databases" },
        { name: "Oracle", category: "Databases" },
        { name: "Microsoft SQL Server", category: "Databases" },
        { name: "Redis", category: "Databases" },
        { name: "SQLite", category: "Databases" },
        { name: "Elasticsearch", category: "Databases" },
        { name: "Firebase", category: "Databases" },
        { name: "Cassandra", category: "Databases" },

        // AI and Machine Learning
        { name: "TensorFlow", category: "AI & Machine Learning" },
        { name: "PyTorch", category: "AI & Machine Learning" },
        { name: "Scikit-learn", category: "AI & Machine Learning" },
        { name: "Keras", category: "AI & Machine Learning" },
        { name: "Machine Learning", category: "AI & Machine Learning" },
        { name: "Deep Learning", category: "AI & Machine Learning" },
        { name: "Natural Language Processing (NLP)", category: "AI & Machine Learning" },
        { name: "Computer Vision", category: "AI & Machine Learning" },
        { name: "Generative AI / LLMs", category: "AI & Machine Learning" },
        { name: "Prompt Engineering", category: "AI & Machine Learning" },
        { name: "LangChain", category: "AI & Machine Learning" },
        { name: "OpenCV", category: "AI & Machine Learning" },

        // Data Science
        { name: "Pandas", category: "Data Science" },
        { name: "NumPy", category: "Data Science" },
        { name: "Power BI", category: "Data Science" },
        { name: "Tableau", category: "Data Science" },
        { name: "Matplotlib", category: "Data Science" },
        { name: "Seaborn", category: "Data Science" },
        { name: "Apache Spark", category: "Data Science" },
        { name: "Data Analysis", category: "Data Science" },
        { name: "Data Visualization", category: "Data Science" },
        { name: "Statistical Modeling", category: "Data Science" },
        { name: "ETL Pipelines", category: "Data Science" },
        { name: "Excel / Power Query", category: "Data Science" },

        // Cloud Computing
        { name: "AWS", category: "Cloud Computing" },
        { name: "Azure", category: "Cloud Computing" },
        { name: "Google Cloud Platform (GCP)", category: "Cloud Computing" },
        { name: "AWS Lambda", category: "Cloud Computing" },
        { name: "AWS EC2 / S3", category: "Cloud Computing" },
        { name: "Serverless Architecture", category: "Cloud Computing" },

        // DevOps
        { name: "Docker", category: "DevOps" },
        { name: "Kubernetes", category: "DevOps" },
        { name: "Jenkins", category: "DevOps" },
        { name: "GitHub Actions", category: "DevOps" },
        { name: "CI/CD Pipelines", category: "DevOps" },
        { name: "Terraform", category: "DevOps" },
        { name: "Ansible", category: "DevOps" },
        { name: "Linux / Unix Administration", category: "DevOps" },
        { name: "Nginx", category: "DevOps" },
        { name: "Prometheus & Grafana", category: "DevOps" },

        // Cybersecurity
        { name: "Network Security", category: "Cybersecurity" },
        { name: "Penetration Testing", category: "Cybersecurity" },
        { name: "Ethical Hacking", category: "Cybersecurity" },
        { name: "OWASP Top 10", category: "Cybersecurity" },
        { name: "OAuth 2.0 / JWT", category: "Cybersecurity" },
        { name: "Cryptography", category: "Cybersecurity" },
        { name: "Vulnerability Assessment", category: "Cybersecurity" },
        { name: "SIEM / Security Monitoring", category: "Cybersecurity" },

        // Software Testing
        { name: "JUnit", category: "Software Testing" },
        { name: "Mockito", category: "Software Testing" },
        { name: "Selenium", category: "Software Testing" },
        { name: "Playwright", category: "Software Testing" },
        { name: "Cypress", category: "Software Testing" },
        { name: "Postman / API Testing", category: "Software Testing" },
        { name: "TestNG", category: "Software Testing" },
        { name: "Jest", category: "Software Testing" },
        { name: "Unit & Integration Testing", category: "Software Testing" },

        // Tools and Frameworks
        { name: "Git", category: "Tools & Frameworks" },
        { name: "GitHub / GitLab", category: "Tools & Frameworks" },
        { name: "Maven", category: "Tools & Frameworks" },
        { name: "Gradle", category: "Tools & Frameworks" },
        { name: "IntelliJ IDEA", category: "Tools & Frameworks" },
        { name: "VS Code", category: "Tools & Frameworks" },
        { name: "Jira", category: "Tools & Frameworks" },
        { name: "Agile / Scrum", category: "Tools & Frameworks" },
        { name: "Swagger / OpenAPI", category: "Tools & Frameworks" }
    ];

    const PROGRAMMING_LANGUAGES = [
        { name: "Java", category: "Enterprise / Backend" },
        { name: "Python", category: "AI / Data / Backend" },
        { name: "C", category: "Systems / Core" },
        { name: "C++", category: "Systems / Performance" },
        { name: "JavaScript", category: "Web / Full Stack" },
        { name: "TypeScript", category: "Web / Scalable JS" },
        { name: "PHP", category: "Web Backend" },
        { name: "R", category: "Data / Statistics" },
        { name: "Go", category: "Cloud / Backend" },
        { name: "Kotlin", category: "Android / JVM" },
        { name: "Swift", category: "iOS / Apple" },
        { name: "SQL", category: "Databases / Queries" },
        { name: "HTML", category: "Web Markup" },
        { name: "CSS", category: "Web Styling" }
    ];

    const PROGRAMMING_LANGUAGE_SET = new Set(
        PROGRAMMING_LANGUAGES.map((item) => item.name.toLowerCase())
    );

    const EXPERIENCE_LEVELS = [
        { label: "Internship / Student", badge: "0 yrs", hint: "College students & trainees" },
        { label: "Entry-Level / Fresher (0–1 years)", badge: "0–1 yrs", hint: "Recent graduates & starters" },
        { label: "Junior (1–3 years)", badge: "1–3 yrs", hint: "Early-career developers" },
        { label: "Mid-Level (3–5 years)", badge: "3–5 yrs", hint: "Independent engineers" },
        { label: "Senior (5+ years)", badge: "5+ yrs", hint: "Lead & senior specialists" }
    ];

    const JOB_ROLES = [
        { name: "Java Developer", category: "Backend" },
        { name: "Python Developer", category: "Backend / AI" },
        { name: "Software Developer", category: "Engineering" },
        { name: "Full Stack Developer", category: "Full Stack" },
        { name: "Frontend Developer", category: "Frontend" },
        { name: "Backend Developer", category: "Backend" },
        { name: "AI Engineer", category: "AI & ML" },
        { name: "Machine Learning Engineer", category: "AI & ML" },
        { name: "Data Scientist", category: "Data Science" },
        { name: "Data Analyst", category: "Analytics" },
        { name: "Data Engineer", category: "Data Pipelines" },
        { name: "Web Developer", category: "Web" },
        { name: "UI/UX Designer", category: "Design" },
        { name: "Cloud Engineer", category: "Cloud" },
        { name: "DevOps Engineer", category: "DevOps" },
        { name: "Cybersecurity Analyst", category: "Security" },
        { name: "Database Administrator", category: "Databases" },
        { name: "Software Tester", category: "QA & Testing" },
        { name: "Mobile App Developer", category: "Mobile" },
        { name: "Intern", category: "Entry Level" }
    ];

    const LOCATION_OPTIONS = [
        { name: "Chennai", category: "Tamil Nadu" },
        { name: "Bangalore", category: "Karnataka" },
        { name: "Coimbatore", category: "Tamil Nadu" },
        { name: "Erode", category: "Tamil Nadu" },
        { name: "Namakkal", category: "Tamil Nadu" },
        { name: "Salem", category: "Tamil Nadu" },
        { name: "Hyderabad", category: "Telangana" },
        { name: "Pune", category: "Maharashtra" },
        { name: "Mumbai", category: "Maharashtra" },
        { name: "Delhi", category: "NCR" },
        { name: "Remote", category: "Remote" },
        { name: "Work From Home", category: "Remote" },
        { name: "Anywhere", category: "Flexible" }
    ];

    return {
        EDUCATION_OPTIONS,
        SKILLS_CATALOG,
        PROGRAMMING_LANGUAGES,
        PROGRAMMING_LANGUAGE_SET,
        EXPERIENCE_LEVELS,
        JOB_ROLES,
        LOCATION_OPTIONS
    };
})();
