package me.filmemo.filmemopro.activities;
/*
 * Created by Taras Kortunov on 2018-07-19.
 */

/**
 * @author Taras Kortunov
 */
public interface StdExtras {

    int CREATE_ENTITY_REQ_CODE = 1;
    int UPDATE_ENTITY_REQ_CODE = 2;

    String PREFIX = "me.filmemo.filmemopro.activities";
    String EXTRA_ACTION = PREFIX + ".action";
    String EXTRA_TITLE = PREFIX + ".title";
    String EXTRA_DESC = PREFIX + ".desc";
    String EXTRA_OBJ = PREFIX + ".object";
    String EXTRA_ID = PREFIX + ".id";

    interface ExtraActionValues {
        String ADD = "add";
        String EDIT = "edit";
    }

}
