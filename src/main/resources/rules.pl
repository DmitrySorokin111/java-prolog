:- dynamic student/2.

passed(Name) :-
    student(Name, Score),
    Score >= 60.

excellent(Name) :-
    student(Name, Score),
    Score >= 85.