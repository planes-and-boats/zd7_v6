package com.example.college.data.local

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DatabaseSeeder {
    fun seedDatabase(context: Context, db: AppDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            if (db.userDao().getUsersCount() > 0) return@launch

            val studentDao = db.studentDao()
            val teacherDao = db.teacherDao()
            val specialtyDao = db.specialtyDao()
            val groupDao = db.groupDao()
            val crossRefDao = db.crossRefDao()
            val userDao = db.userDao()

            // Логины и пароли
            userDao.insertUser(UserEntity(email = "admin@college.ru", password = "123456", role = "admin"))
            userDao.insertUser(UserEntity(email = "teacher@college.ru", password = "123456", role = "teacher"))
            userDao.insertUser(UserEntity(email = "student@college.ru", password = "123456", role = "student"))

            // Группы
            val groups = listOf(
                GroupEntity(id = 1, name = "ВЕБ-21"),
                GroupEntity(id = 2, name = "СА-22"),
                GroupEntity(id = 3, name = "ПРОГ-23"),
                GroupEntity(id = 4, name = "ДИЗ-24")
            )
            groups.forEach { groupDao.insertGroup(it) }

            // Специальности
            val specialties = listOf(
                SpecialtyEntity(id = 1, name = "Веб-разработка", code = "09.02.07"),
                SpecialtyEntity(id = 2, name = "Системное администрирование", code = "09.02.06"),
                SpecialtyEntity(id = 3, name = "Программирование", code = "09.02.03"),
                SpecialtyEntity(id = 4, name = "Дизайн", code = "54.02.01")
            )
            specialties.forEach { specialtyDao.insertSpecialty(it) }

            // Преподаватели
            val teachers = listOf(
                TeacherEntity(id = 1, email = "teacher1@college.ru", fullName = "Иванов Иван Иванович", photoUrl = "https://picsum.photos/id/1012/200", currentHours = 800),
                TeacherEntity(id = 2, email = "teacher2@college.ru", fullName = "Петрова Мария Сергеевна", photoUrl = "https://picsum.photos/id/1027/200", currentHours = 1500),
                TeacherEntity(id = 3, email = "teacher3@college.ru", fullName = "Сидоров Алексей Петрович", photoUrl = "https://picsum.photos/id/1011/200", currentHours = 1200),
                TeacherEntity(id = 4, email = "teacher4@college.ru", fullName = "Кузнецова Ольга Владимировна", photoUrl = "https://picsum.photos/id/1025/200", currentHours = 1600),
                TeacherEntity(id = 5, email = "teacher5@college.ru", fullName = "Смирнов Дмитрий Андреевич", photoUrl = "https://picsum.photos/id/1005/200", currentHours = 600),
                TeacherEntity(id = 6, email = "teacher@college.ru", fullName = "Прекрасный Принц", photoUrl = "https://picsum.photos/id/1012/200", currentHours = 1600)
            )
            teachers.forEach { teacherDao.insertTeacher(it) }

            // Студенты (БЕЗ teacherId)
            val students = listOf(
                StudentEntity(id = 1, email = "student1@college.ru", fullName = "Алексеев Антон", birthDate = "2005-05-15", photoUrl = "https://picsum.photos/id/1/200", course = 2, groupName = "ВЕБ-21", ticketNumber = "1001", isBudget = true),
                StudentEntity(id = 2, email = "student2@college.ru", fullName = "Борисова Елена", birthDate = "2004-11-20", photoUrl = "https://picsum.photos/id/2/200", course = 2, groupName = "ВЕБ-21", ticketNumber = "1002", isBudget = false),
                StudentEntity(id = 3, email = "student3@college.ru", fullName = "Васильев Игорь", birthDate = "2005-02-10", photoUrl = "https://picsum.photos/id/3/200", course = 2, groupName = "ВЕБ-21", ticketNumber = "1003", isBudget = true),
                StudentEntity(id = 4, email = "student4@college.ru", fullName = "Григорьева Ольга", birthDate = "2005-08-05", photoUrl = "https://picsum.photos/id/4/200", course = 2, groupName = "ВЕБ-21", ticketNumber = "1004", isBudget = false),
                StudentEntity(id = 5, email = "student5@college.ru", fullName = "Дмитриев Павел", birthDate = "2005-12-12", photoUrl = "https://picsum.photos/id/5/200", course = 2, groupName = "ВЕБ-21", ticketNumber = "1005", isBudget = true),
                StudentEntity(id = 6, email = "student6@college.ru", fullName = "Егорова Мария", birthDate = "2004-03-25", photoUrl = "https://picsum.photos/id/6/200", course = 2, groupName = "СА-22", ticketNumber = "2001", isBudget = true),
                StudentEntity(id = 7, email = "student7@college.ru", fullName = "Жуков Артем", birthDate = "2004-07-14", photoUrl = "https://picsum.photos/id/7/200", course = 2, groupName = "СА-22", ticketNumber = "2002", isBudget = false),
                StudentEntity(id = 8, email = "student8@college.ru", fullName = "Зайцева Анна", birthDate = "2004-09-30", photoUrl = "https://picsum.photos/id/8/200", course = 2, groupName = "СА-22", ticketNumber = "2003", isBudget = true),
                StudentEntity(id = 9, email = "student9@college.ru", fullName = "Иванов Никита", birthDate = "2004-01-18", photoUrl = "https://picsum.photos/id/9/200", course = 2, groupName = "СА-22", ticketNumber = "2004", isBudget = false),
                StudentEntity(id = 10, email = "student10@college.ru", fullName = "Козлова Дарья", birthDate = "2004-06-22", photoUrl = "https://picsum.photos/id/10/200", course = 2, groupName = "СА-22", ticketNumber = "2005", isBudget = true),
                StudentEntity(id = 11, email = "student11@college.ru", fullName = "Лебедев Сергей", birthDate = "2003-04-11", photoUrl = "https://picsum.photos/id/11/200", course = 3, groupName = "ПРОГ-23", ticketNumber = "3001", isBudget = true),
                StudentEntity(id = 12, email = "student12@college.ru", fullName = "Морозова Екатерина", birthDate = "2003-10-07", photoUrl = "https://picsum.photos/id/12/200", course = 3, groupName = "ПРОГ-23", ticketNumber = "3002", isBudget = false),
                StudentEntity(id = 13, email = "student13@college.ru", fullName = "Никитин Владимир", birthDate = "2003-08-19", photoUrl = "https://picsum.photos/id/13/200", course = 3, groupName = "ПРОГ-23", ticketNumber = "3003", isBudget = true),
                StudentEntity(id = 14, email = "student14@college.ru", fullName = "Орлова Ксения", birthDate = "2003-12-03", photoUrl = "https://picsum.photos/id/14/200", course = 3, groupName = "ПРОГ-23", ticketNumber = "3004", isBudget = false),
                StudentEntity(id = 15, email = "student15@college.ru", fullName = "Павлов Максим", birthDate = "2003-05-28", photoUrl = "https://picsum.photos/id/15/200", course = 3, groupName = "ПРОГ-23", ticketNumber = "3005", isBudget = true),
                StudentEntity(id = 16, email = "student16@college.ru", fullName = "Романова Полина", birthDate = "2002-02-14", photoUrl = "https://picsum.photos/id/16/200", course = 1, groupName = "ДИЗ-24", ticketNumber = "4001", isBudget = true),
                StudentEntity(id = 17, email = "student17@college.ru", fullName = "Соколов Андрей", birthDate = "2002-09-09", photoUrl = "https://picsum.photos/id/17/200", course = 1, groupName = "ДИЗ-24", ticketNumber = "4002", isBudget = false),
                StudentEntity(id = 18, email = "student18@college.ru", fullName = "Титова Виктория", birthDate = "2002-11-25", photoUrl = "https://picsum.photos/id/18/200", course = 1, groupName = "ДИЗ-24", ticketNumber = "4003", isBudget = true),
                StudentEntity(id = 19, email = "student19@college.ru", fullName = "Устинов Георгий", birthDate = "2002-07-01", photoUrl = "https://picsum.photos/id/19/200", course = 1, groupName = "ДИЗ-24", ticketNumber = "4004", isBudget = false),
                StudentEntity(id = 20, email = "student20@college.ru", fullName = "Федорова Алиса", birthDate = "2002-03-17", photoUrl = "https://picsum.photos/id/20/200", course = 1, groupName = "ДИЗ-24", ticketNumber = "4005", isBudget = true),
                StudentEntity(id = 21, email = "student@college.ru", fullName = "Городской Мышелов", birthDate = "2005-05-15", photoUrl = "https://picsum.photos/id/21/200", course = 2, groupName = "СА-22", ticketNumber = "5001", isBudget = true)
            )
            students.forEach { studentDao.insertStudent(it) }

            // Связи
            listOf(1L, 2L, 3L, 4L, 5L).forEach { studentId ->
                crossRefDao.insertStudentSpecialty(StudentSpecialtyCrossRef(studentId = studentId, specialtyId = 1, isBudget = studentId % 2 == 0L))
            }
            listOf(6L, 7L, 8L, 9L, 10L, 21L).forEach { studentId ->
                crossRefDao.insertStudentSpecialty(StudentSpecialtyCrossRef(studentId = studentId, specialtyId = 2, isBudget = studentId % 2 == 0L))
            }
            listOf(11L, 12L, 13L, 14L, 15L).forEach { studentId ->
                crossRefDao.insertStudentSpecialty(StudentSpecialtyCrossRef(studentId = studentId, specialtyId = 3, isBudget = studentId % 2 == 0L))
            }
            listOf(16L, 17L, 18L, 19L, 20L).forEach { studentId ->
                crossRefDao.insertStudentSpecialty(StudentSpecialtyCrossRef(studentId = studentId, specialtyId = 4, isBudget = studentId % 2 == 0L))
            }

            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 1, specialtyId = 1, hours = 400))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 1, specialtyId = 3, hours = 400))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 2, specialtyId = 1, hours = 800))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 2, specialtyId = 2, hours = 700))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 3, specialtyId = 3, hours = 600))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 3, specialtyId = 4, hours = 600))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 4, specialtyId = 2, hours = 800))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 4, specialtyId = 4, hours = 800))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 5, specialtyId = 1, hours = 600))
            // Прекрасный Принц (id=6) ведет ВСЕ специальности
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 6, specialtyId = 1, hours = 400))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 6, specialtyId = 2, hours = 400))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 6, specialtyId = 3, hours = 400))
            crossRefDao.insertTeacherSpecialty(TeacherSpecialtyCrossRef(teacherId = 6, specialtyId = 4, hours = 400))
        }
    }
}