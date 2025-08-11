
public class Main{
    public void foo(){
        doo(1 , 2);
        foo();
        System.out.println("Foo called");
    }
    public void doo(int x, int y){
        System.out.println("doo called")
    }
    public void goo(List<String> listOfString){
        foo(x);
        System.out.println("Goo called");
    }
}