package Edunova.Interfaces.Emplois;

import Edunova.Entities.Parent;
import Edunova.Interfaces.IService;

import java.util.List;

public interface IParentService extends IService<Parent>{
    /**
     * @param classeId  primary key of the class
     * @return every parent whose child belongs to the given class
     */
    List<Parent> getByClasseId(int classeId);
}
