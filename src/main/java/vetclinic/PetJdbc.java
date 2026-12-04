
package vetclinic;

import java.sql.*;

public class PetJdbc {

    private static final String URL =
            "jdbc:mysql://localhost:3306/vetclinic";

    private static final String USER = requiredEnvironmentVariable("VETCLINIC_DB_USER");
    private static final String PASSWORD = requiredEnvironmentVariable("VETCLINIC_DB_PASSWORD");

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable before running this application.");
        }
        return value;
    }

    public static void main(String[] args) {

        String sql = """
                SELECT p.pet_id, p.pet_name, s.species_name
                FROM pet p
                JOIN species s ON p.species_id = s.species_id
                """;

        // Display all pets
        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);

                Statement statement = connection.createStatement();

                ResultSet resultSet = statement.executeQuery(sql)
        ) {

            System.out.println("All pets:");

            while (resultSet.next()) {

                int id = resultSet.getInt("pet_id");
                String name = resultSet.getString("pet_name");
                String species = resultSet.getString("species_name");

                System.out.println(
                        id + " | " + name + " | " + species
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Search for a pet by name
        System.out.println("\nSearch result:");

        findPetsByName("Rex");
    }

    // Task 8: Search pets safely using PreparedStatement
    public static void findPetsByName(String name) {

        String sql = """
                SELECT p.pet_id, p.pet_name, s.species_name
                FROM pet p
                JOIN species s ON p.species_id = s.species_id
                WHERE p.pet_name = ?
                """;

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            // Set the search value safely
            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    System.out.println(
                            resultSet.getInt("pet_id") + " | " +
                                    resultSet.getString("pet_name") + " | " +
                                    resultSet.getString("species_name")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
