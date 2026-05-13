package Edunova.Interfaces.Emplois;

import Edunova.Entities.Seance;
import Edunova.Interfaces.IService;

import java.util.List;

public interface ISeanceService extends IService<Seance> {
    String detecterConflits(Seance seance);

    /**
     * @param classeId  primary key of the class
     * @return all sessions taught to the given class, ordered by day and time
     */
    List<Seance> getByClasse(int classeId);

    /**
     * @param teacherId  primary key of the teacher
     * @return all sessions taught by the given teacher, ordered by day and time
     */
    List<Seance> getByTeacher(int teacherId);

    /**
     * @param id  primary key
     * @return the matching session, or {@code null} when not found
     */
    Seance getById(int id);
}
