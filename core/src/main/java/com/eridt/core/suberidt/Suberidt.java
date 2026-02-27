package com.eridt.core.suberidt;

import com.eridt.core.membership.SuberidtMembership;
import com.eridt.core.post.Post;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Suberidt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;
    private String topic;

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "owner_name")
    private String ownerName;

    @OneToMany(mappedBy = "suberidt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts= new ArrayList<>();

    @OneToMany(mappedBy = "suberidt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SuberidtMembership> members = new ArrayList<>();

    public List<SuberidtMembership> getMembers() { return members; }
    public void setMembers(List<SuberidtMembership> members) { this.members = members; }

    public Suberidt() {}

    public Suberidt(String name, String topic, Long ownerId, String ownerName) {
        this.name = name;
        this.topic = topic;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<Post> getPosts() {
        return posts;
    }

    public void setPosts(List<Post> posts) {
        this.posts = posts;
    }
}
