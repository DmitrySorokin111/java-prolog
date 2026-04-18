package com.example;

import org.jpl7.*;

import java.lang.Integer;
import java.sql.*;
import java.util.List;
import java.util.Map;

public class PrologJavaIntegration {

    /**
     * Путь к БД
     */
    private static final String DB_URL = "jdbc:sqlite:students.db";
    /**
     * Путь к Prolog файлу
     */
    private static final String PROLOG_FILE = "target/classes/rules.pl";

    public static void main(String[] args) {
        createDatabase();
        consultRules();
        loadStudentsToProlog();
        printPassedStudents();
        System.out.println();
        printExcellentStudents();
    }

    /**
     * Создание и заполнение БД
     */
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

    /**
     * Подключение Prolog и загрузка файла с правилами
     */
    private static void consultRules() {
        Query prologQuery = new Query("consult", new Term[]{new Atom(PROLOG_FILE)});
        if (!prologQuery.hasSolution()) {
            System.err.println("Ошибка загрузки файла Prolog: " + PROLOG_FILE);
            throw new IllegalStateException();
        }
    }

    /**
     * Загрузка данных из БД и добавление их в Prolog
     */
    private static void loadStudentsToProlog() {
        var students = loadStudentsFromDb();
        for (var student : students) {
            String fact = String.format("student('%s', %d)", student.name, student.score);
            new Query("assertz", new Term[]{Util.textToTerm(fact)}).hasSolution();
        }
    }

    private static List<Student> loadStudentsFromDb() {
        List<Student> students = new java.util.ArrayList<>();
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

    /**
     * Вывести на экран всех сдавших студентов
     */
    private static void printPassedStudents() {
        System.out.println("Сдали экзамен:");
        Query passedQuery = new Query("passed", new Term[]{new Variable("X")});
        while (passedQuery.hasMoreSolutions()) {
            Map<String, Term> solution = passedQuery.nextSolution();
            System.out.println(solution.get("X").toString());
        }
    }

    /**
     * Вывести на экран всех студентов, сдавших на отлично
     */
    private static void printExcellentStudents() {
        System.out.println("Отличники:");
        Query excellentQuery = new Query("excellent", new Term[]{new org.jpl7.Variable("X")});
        while (excellentQuery.hasMoreSolutions()) {
            Map<String, Term> solution = excellentQuery.nextSolution();
            System.out.println(solution.get("X").toString());
        }
    }

    private static record Student(String name, int score) {}
}
