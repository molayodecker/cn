package en.openvem.standardv2.model;

import java.util.List;

/* loaded from: classes3.dex */
public class AdDataModel {
    private int id;
    private List<?> images;
    private int play_status;
    private int size;
    private String video_image = "";
    private String video_url = "";
    private String type = "";
    private String position_code = "";

    public void setSize(int size) {
        this.size = size;
    }

    public int getSize() {
        return this.size;
    }

    public void setVideo_image(String video_image) {
        this.video_image = video_image;
    }

    public String getVideo_image() {
        return this.video_image;
    }

    public void setVideo_url(String video_url) {
        this.video_url = video_url;
    }

    public String getVideo_url() {
        return this.video_url;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return this.type;
    }

    public void setPosition_code(String position_code) {
        this.position_code = position_code;
    }

    public String getPosition_code() {
        return this.position_code;
    }

    public void setImages(List<?> images) {
        this.images = images;
    }

    public List<?> getImages() {
        return this.images;
    }

    public void setPlay_status(int play_status) {
        this.play_status = play_status;
    }

    public int getPlay_status() {
        return this.play_status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }
}
