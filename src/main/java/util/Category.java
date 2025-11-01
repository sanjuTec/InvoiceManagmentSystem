package util;

public enum Category {

    GENERAL(1, "General"),
    BEVERAGE(2, "Beverage"),
    GROCERY(3, "Grocery"),
    ELECTRONICS(4, "Electronics");

    private final int id;
    private final String name;

    Category(int id, String name) {
        this.id = id;
        this.name = name;
    }
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public static Category fromName(String name) {
        for (Category c : Category.values()) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

    public static Category formId(int id){
        for (Category c:Category.values()){
            if(c.getId() == id){
                return c;
            }
        }
        return null;
    }
}
