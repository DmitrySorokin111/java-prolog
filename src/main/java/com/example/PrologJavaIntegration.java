package com.example;

import org.jpl7.Query;
import org.jpl7.Term;

import java.sql.*;
import java.util.Map;

public class PrologJavaIntegration {

    // Путь к вашей базе данных
    private static final String DB_URL = "jdbc:sqlite:students.db";
    // Путь к вашему Prolog файлу
    private static final String PROLOG_FILE = "target/classes/rules.pl";

    public static void main(String[] args) {
        // 1. Создаём и заполняем БД
        createDatabase();

        // 2. Подключаем Prolog и загружаем файл
        Query prologQuery = new Query("consult", new Term[]{new org.jpl7.Atom(PROLOG_FILE)});
        if (!prologQuery.hasSolution()) {
            System.err.println("Ошибка загрузки файла Prolog: " + PROLOG_FILE);
            return;
        }

        // 3. Загружаем данные из БД
        var students = loadStudentsFromDb();

        // 4. Добавляем их в Prolog как факты student(name, score)
        for (var student : students) {
            String fact = String.format("student('%s', %d)", student.name, student.score);
            // execute/1 используется для assertz
            new Query("assertz", new Term[]{org.jpl7.Util.textToTerm(fact)}).hasSolution();
        }

        // 5. Получаем всех, кто сдал
        System.out.println("Сдали экзамен:");
        Query passedQuery = new Query("passed", new Term[]{new org.jpl7.Variable("X")});
        while (passedQuery.hasMoreSolutions()) {
            Map<String, Term> solution = passedQuery.nextSolution();
            System.out.println(solution.get("X").toString());
        }

        System.out.println();

        // 6. Получаем отличников
        System.out.println("Отличники:");
        Query excellentQuery = new Query("excellent", new Term[]{new org.jpl7.Variable("X")});
        while (excellentQuery.hasMoreSolutions()) {
            Map<String, Term> solution = excellentQuery.nextSolution();
            System.out.println(solution.get("X").toString());
        }
    }

    private static void createDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS students");
            stmt.execute("""
                CREATE TABLE students (
                    name TEXT,
                    score INTEGER
                )
            """);

            // Добавление данных
            String sql = "INSERT INTO students (name, score) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                Object[][] data = {
                        {"Anna", 90}, {"Boris", 56}, {"Katya", 74}, {"Oleg", 45}, {"Maria", 88}
                };
                for (Object[] row : data) {
                    pstmt.setString(1, (String) row[0]);
                    pstmt.setInt(2, (Integer) row[1]);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("База данных успешно создана.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static record Student(String name, int score) {}

    private static java.util.List<Student> loadStudentsFromDb() {
        java.util.List<Student> students = new java.util.ArrayList<>();
        String sql = "SELECT name, score FROM students";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(rs.getString("name"), rs.getInt("score")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }
}
