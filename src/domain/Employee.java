package domain;

public class Employee extends Customer {
    private static final long serialVersionUID = 1L;

    public Employee(int id, String name){
        super(id,name);
    }

    @Override 
    public String getInfo(){
        return "id: " + id + " ,Employee: " + name;
    }
}
