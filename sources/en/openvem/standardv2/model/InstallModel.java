package en.openvem.standardv2.model;

/* loaded from: classes.dex */
public class InstallModel {
    private int floor_id;
    private int floor_num;
    private int shop_id;
    private int template_id;
    private int install_status = 0;
    private String machine_name = "";
    private String machine_no = "";
    private String phone = "";
    private String drive_uart_name = "";
    private String elevator_uart_name = "";
    private boolean is_first_install = false;
    private int tem = 0;
    private int hum = 0;
    private String device_code = "";
    private String production_time = "";
    private String install_url = "";

    public void setInstall_url(String install_url) {
        this.install_url = install_url;
    }

    public String getInstall_url() {
        return this.install_url;
    }

    public void setInstall_status(int install_status) {
        this.install_status = install_status;
    }

    public int getInstall_status() {
        return this.install_status;
    }

    public void setMachine_name(String machine_name) {
        this.machine_name = machine_name;
    }

    public String getMachine_name() {
        return this.machine_name;
    }

    public void setMachine_no(String machine_no) {
        this.machine_no = machine_no;
    }

    public String getMachine_no() {
        return this.machine_no;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setShop_id(int shop_id) {
        this.shop_id = shop_id;
    }

    public int getShop_id() {
        return this.shop_id;
    }

    public void setDrive_uart_name(String drive_uart_name) {
        this.drive_uart_name = drive_uart_name;
    }

    public String getDrive_uart_name() {
        return this.drive_uart_name;
    }

    public void setElevator_uart_name(String elevator_uart_name) {
        this.elevator_uart_name = elevator_uart_name;
    }

    public String getElevator_uart_name() {
        return this.elevator_uart_name;
    }

    public void setIs_first_install(boolean is_first_install) {
        this.is_first_install = is_first_install;
    }

    public boolean getIs_first_install() {
        return this.is_first_install;
    }

    public void setTemplate_id(int template_id) {
        this.template_id = template_id;
    }

    public int getTemplate_id() {
        return this.template_id;
    }

    public void setFloor_id(int floor_id) {
        this.floor_id = floor_id;
    }

    public int getFloor_id() {
        return this.floor_id;
    }

    public void setTem(int tem) {
        this.tem = tem;
    }

    public int getTem() {
        return this.tem;
    }

    public void setHum(int hum) {
        this.hum = hum;
    }

    public int getHum() {
        return this.hum;
    }

    public void setFloor_num(int floor_num) {
        this.floor_num = floor_num;
    }

    public int getFloor_num() {
        return this.floor_num;
    }

    public void setDevice_code(String device_code) {
        this.device_code = device_code;
    }

    public String getDevice_code() {
        return this.device_code;
    }

    public void setProduction_time(String production_time) {
        this.production_time = production_time;
    }

    public String getProduction_time() {
        return this.production_time;
    }
}
