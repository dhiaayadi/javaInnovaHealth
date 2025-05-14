package entities;

import java.sql.SQLException;
import java.util.List;

public interface CrudFormation<Form> {
    public void ajouter(Form f);
    public void modifier(Form f);
    public void supprimer(int id) throws SQLException;
    public List<Formation> Show();
}
