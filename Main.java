import java.sql.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (
            Connection con = DBConnection.getConnection();
            Scanner sc = new Scanner(System.in)
        ) {

            while (true) {
                System.out.println("\n1. Vote");
                System.out.println("2. View Results");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                if (choice == 1) {
                    sc.nextLine();
                    System.out.print("Enter Voter ID: ");
                    String voterId = sc.nextLine();

                    if (!isValidVoter(con, voterId)) {
                        System.out.println("Invalid voter or already voted.");
                        continue;
                    }

                    displayCandidates(con);
                    System.out.print("Enter Candidate ID: ");
                    int cid = sc.nextInt();

                    if (castVote(con, voterId, cid)) {
                        System.out.println("Vote cast successfully.");
                    } else {
                        System.out.println("Invalid candidate.");
                    }

                } else if (choice == 2) {
                    showResults(con);
                } else if (choice == 3) {
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------- DB METHODS ----------

    static boolean isValidVoter(Connection con, String voterId)
            throws Exception {

        String sql =
            "SELECT has_voted FROM voters WHERE voter_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, voterId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return !rs.getBoolean("has_voted");
        }
        return false;
    }

    static boolean castVote(Connection con, String voterId, int cid)
            throws Exception {

        // get candidate name
        String getNameSql =
            "SELECT name FROM candidates WHERE id=?";
        PreparedStatement ps0 = con.prepareStatement(getNameSql);
        ps0.setInt(1, cid);
        ResultSet rs = ps0.executeQuery();

        if (!rs.next()) return false;

        String candidateName = rs.getString("name");

        // increment vote count
        String voteSql =
            "UPDATE candidates SET votes = votes + 1 WHERE id=?";
        PreparedStatement ps1 = con.prepareStatement(voteSql);
        ps1.setInt(1, cid);
        ps1.executeUpdate();

        // update voter status and voted_for
        String voterSql =
            "UPDATE voters SET has_voted = true, voted_for=? WHERE voter_id=?";
        PreparedStatement ps2 = con.prepareStatement(voterSql);
        ps2.setString(1, candidateName);
        ps2.setString(2, voterId);
        ps2.executeUpdate();

        return true;
    }

    static void displayCandidates(Connection con)
            throws Exception {

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM candidates");

        System.out.println("\n--- Candidates ---");
        while (rs.next()) {
            System.out.println(
                rs.getInt("id") + ". " +
                rs.getString("name")
            );
        }
    }

    static void showResults(Connection con)
            throws Exception {

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM candidates");

        System.out.println("\n--- Voting Results ---");
        while (rs.next()) {
            System.out.println(
                rs.getString("name") + " : " +
                rs.getInt("votes") + " votes"
            );
        }
    }
}
