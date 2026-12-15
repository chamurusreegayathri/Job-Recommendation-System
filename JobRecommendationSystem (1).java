import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * JOB RECOMMENDATION SYSTEM - Software Engineering PBL project (VVITU, 2026-27)
 *
 * Everything is in this ONE file:
 *   1. Job            - a job vacancy
 *   2. Match          - one recommendation result
 *   3. RecommendationService - skill-matching logic (Module 4 of the report)
 *   4. PasswordUtil   - password hashing (security requirement)
 *   5. UserDAO / JobDAO / ApplicationDAO - JDBC + MySQL database access (the "APIs")
 *   6. main()         - console demo that runs WITHOUT a database
 *
 * Run:   javac JobRecommendationSystem.java
 *        java JobRecommendationSystem
 */
public class JobRecommendationSystem {

    // ---------------------------------------------------------------- 1. Job
    /** A job vacancy posted by a recruiter. */
    static class Job {
        int jobId;
        int recruiterId;
        String title, company, location, salary;
        Set<String> requiredSkills;

        Job(int jobId, String title, String company, String location, String salary, String requiredSkillsCsv) {
            this.jobId = jobId; this.title = title; this.company = company;
            this.location = location; this.salary = salary;
            this.requiredSkills = parseSkills(requiredSkillsCsv);
        }

        /** "Java, SQL ,html" -> [java, sql, html] */
        static Set<String> parseSkills(String csv) {
            Set<String> out = new LinkedHashSet<>();
            if (csv == null) return out;
            for (String s : csv.split(",")) {
                String t = s.trim().toLowerCase();
                if (!t.isEmpty()) out.add(t);
            }
            return out;
        }
    }

    // -------------------------------------------------------------- 2. Match
    /** One recommendation result: a job, its match percentage and the verdict. */
    static class Match implements Comparable<Match> {
        final Job job;
        final int percent;
        final String result;
        Match(Job job, int percent) {
            this.job = job; this.percent = percent;
            this.result = percent >= RecommendationService.THRESHOLD ? "Recommended" : "Low match";
        }
        public int compareTo(Match o) { return Integer.compare(o.percent, percent); }
    }

    // ------------------------------------------------ 3. RecommendationService
    /**
     * match % = (matched required skills / total required skills) x 100
     * >= 50 % -> "Recommended", otherwise "Low match"
     */
    static class RecommendationService {
        static final int THRESHOLD = 50;

        /** API: percentage of the job's required skills that the user has. */
        static int matchPercent(Set<String> userSkills, Set<String> requiredSkills) {
            if (requiredSkills == null || requiredSkills.isEmpty()) return 0;
            int matched = 0;
            for (String s : requiredSkills) if (userSkills.contains(s)) matched++;
            return (int) Math.round(100.0 * matched / requiredSkills.size());
        }

        /** API: all jobs with their match %, best match first. */
        static List<Match> recommend(Set<String> userSkills, List<Job> jobs) {
            List<Match> out = new ArrayList<>();
            for (Job j : jobs) out.add(new Match(j, matchPercent(userSkills, j.requiredSkills)));
            Collections.sort(out);
            return out;
        }
    }

    // ----------------------------------------------------------- 4. PasswordUtil
    /** Passwords are stored as salted PBKDF2 hashes, never as plain text. */
    static class PasswordUtil {
        static String hash(String password) {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(password, salt));
        }
        static boolean verify(String password, String stored) {
            String[] p = stored.split(":");
            if (p.length != 2) return false;
            byte[] salt = Base64.getDecoder().decode(p[0]);
            return MessageDigest.isEqual(Base64.getDecoder().decode(p[1]), pbkdf2(password, salt));
        }
        private static byte[] pbkdf2(String password, byte[] salt) {
            try {
                PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            } catch (Exception e) { throw new IllegalStateException(e); }
        }
    }

    // ------------------------------------------------------- 5. Database (JDBC)
    // Change these 3 values for your MySQL, and add the MySQL JDBC driver (mysql-connector-j.jar) to use them.
    static final String DB_URL  = "jdbc:mysql://localhost:3306/job_recommendation?useSSL=false&serverTimezone=UTC";
    static final String DB_USER = "root";
    static final String DB_PASS = "your_password";

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    /** Database access for users. */
    static class UserDAO {
        /** API: create an account. @return false if the e-mail already exists. */
        boolean register(String name, String email, String password, String role) throws SQLException {
            String sql = "INSERT INTO users (full_name,email,password_hash,role) VALUES (?,?,?,?)";
            try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, name); ps.setString(2, email);
                ps.setString(3, PasswordUtil.hash(password)); ps.setString(4, role);
                return ps.executeUpdate() == 1;
            } catch (SQLIntegrityConstraintViolationException duplicate) { return false; }
        }

        /** API: check e-mail + password. @return the user's id, or -1 if wrong. */
        int login(String email, String password) throws SQLException {
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT user_id, password_hash FROM users WHERE email=?")) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) return rs.getInt("user_id");
                }
            }
            return -1;
        }

        /** API: save the job seeker's profile and skills (e.g. "Java,SQL,HTML"). */
        boolean updateProfile(int userId, String qualification, String experience, String skillsCsv) throws SQLException {
            String sql = "UPDATE users SET qualification=?, experience=?, skills=? WHERE user_id=?";
            try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, qualification); ps.setString(2, experience);
                ps.setString(3, skillsCsv); ps.setInt(4, userId);
                return ps.executeUpdate() == 1;
            }
        }

        /** API: get a user's skills from the database. */
        Set<String> getSkills(int userId) throws SQLException {
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT skills FROM users WHERE user_id=?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Job.parseSkills(rs.getString(1)) : new HashSet<>(); }
            }
        }
    }

    /** Database access for job vacancies. */
    static class JobDAO {
        /** API: recruiter posts a job. */
        boolean addJob(int recruiterId, String title, String company, String location, String salary, String skillsCsv) throws SQLException {
            String sql = "INSERT INTO jobs (recruiter_id,title,company,location,salary,required_skills) VALUES (?,?,?,?,?,?)";
            try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, recruiterId); ps.setString(2, title); ps.setString(3, company);
                ps.setString(4, location); ps.setString(5, salary); ps.setString(6, skillsCsv);
                return ps.executeUpdate() == 1;
            }
        }

        /** API: recruiter deletes his own job. */
        boolean deleteJob(int jobId, int recruiterId) throws SQLException {
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM jobs WHERE job_id=? AND recruiter_id=?")) {
                ps.setInt(1, jobId); ps.setInt(2, recruiterId);
                return ps.executeUpdate() == 1;
            }
        }

        /** API: search jobs. Any filter can be null/empty to ignore it. */
        List<Job> search(String keyword, String location, String company) throws SQLException {
            StringBuilder sql = new StringBuilder("SELECT * FROM jobs WHERE 1=1");
            List<String> args = new ArrayList<>();
            if (notBlank(keyword))  { sql.append(" AND (title LIKE ? OR required_skills LIKE ?)"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); }
            if (notBlank(location)) { sql.append(" AND location LIKE ?"); args.add("%" + location + "%"); }
            if (notBlank(company))  { sql.append(" AND company LIKE ?");  args.add("%" + company + "%"); }
            sql.append(" ORDER BY posted_at DESC");
            List<Job> list = new ArrayList<>();
            try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
                for (int i = 0; i < args.size(); i++) ps.setString(i + 1, args.get(i));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Job j = new Job(rs.getInt("job_id"), rs.getString("title"), rs.getString("company"),
                                        rs.getString("location"), rs.getString("salary"), rs.getString("required_skills"));
                        j.recruiterId = rs.getInt("recruiter_id");
                        list.add(j);
                    }
                }
            }
            return list;
        }
        private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }
    }

    /** Database access for applications. */
    static class ApplicationDAO {
        /** API: apply for a job. @return false if already applied. */
        boolean apply(int jobId, int userId) throws SQLException {
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("INSERT INTO applications (job_id,user_id) VALUES (?,?)")) {
                ps.setInt(1, jobId); ps.setInt(2, userId);
                return ps.executeUpdate() == 1;
            } catch (SQLIntegrityConstraintViolationException duplicate) { return false; }
        }

        /** API: the user's applications with status, e.g. "Java Developer - TechSoft : APPLIED". */
        List<String> viewStatus(int userId) throws SQLException {
            String sql = "SELECT j.title, j.company, a.status FROM applications a "
                       + "JOIN jobs j ON a.job_id=j.job_id WHERE a.user_id=? ORDER BY a.applied_at DESC";
            List<String> out = new ArrayList<>();
            try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) out.add(rs.getString(1) + " - " + rs.getString(2) + " : " + rs.getString(3));
                }
            }
            return out;
        }
    }

    // ------------------------------------------------------------- 6. main()
    /** Console demo - works without any database. */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Sample job vacancies (in the full system these come from the MySQL 'jobs' table)
        List<Job> jobs = Arrays.asList(
            new Job(1, "Java Developer",   "TechSoft", "Hyderabad", "6 LPA", "Java,SQL"),
            new Job(2, "Web Developer",    "WebWorks", "Guntur",    "4 LPA", "HTML,CSS,JavaScript"),
            new Job(3, "Python Developer", "DataCorp", "Bengaluru", "7 LPA", "Python,SQL"),
            new Job(4, "Database Admin",   "InfoSys",  "Chennai",   "5 LPA", "SQL,MySQL"));

        System.out.println("=== JOB RECOMMENDATION SYSTEM ===");
        System.out.print("Enter your skills (comma separated, e.g. Java,SQL,HTML): ");
        Set<String> skills = Job.parseSkills(sc.nextLine());

        System.out.println("\nJobs for you (best match first):");
        for (Match m : RecommendationService.recommend(skills, jobs)) {
            System.out.printf("%-18s %-9s %-10s %3d%%  %s%n",
                    m.job.title, m.job.company, m.job.location, m.percent, m.result);
        }
    }
}
