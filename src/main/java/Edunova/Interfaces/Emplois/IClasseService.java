package Edunova.Interfaces.Emplois;

import Edunova.Entities.Classe;
import Edunova.Interfaces.IService;

public interface IClasseService extends IService<Classe> {
    String getReferencesDetails(int classeId);

    /**
     * Looks up a single class by its primary key.
     *
     * @param id  primary key
     * @return the matching class, or {@code null} when not found
     */
    Classe getById(int id);
}
