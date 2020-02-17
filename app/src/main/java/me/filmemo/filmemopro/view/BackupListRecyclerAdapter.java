package me.filmemo.filmemopro.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.StorageUtil;

public class BackupListRecyclerAdapter extends RecyclerView.Adapter<BackupListRecyclerAdapter.BackupFileViewHolder>  {

    private List<File> files;
    private View.OnClickListener clickListener;

    public BackupListRecyclerAdapter(List<File> files, View.OnClickListener clickListener) {
        this.files = files;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public BackupFileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BackupFileViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.backup_recycler_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BackupFileViewHolder holder, int position) {
        if(files != null) {
            File tag = files.get(position);
            if(tag != null) {
                holder.getMenuButton().setTag(tag);
                holder.itemView.setTag(tag);
                holder.itemView.setOnClickListener(clickListener);
                holder.updateUI();
            }
        }
    }

    @Override
    public int getItemCount() {
        return files != null ? files.size() : 0;
    }

    public void setList(List<File> files) {
        this.files = files;
        notifyDataSetChanged();
    }

    static class BackupFileViewHolder extends RecyclerView.ViewHolder {

        private SimpleDateFormat fileDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        private TextView fileDate;
        private TextView fileSize;
        private ImageButton menuButton;

        BackupFileViewHolder(View itemView) {
            super(itemView);
            fileDate = itemView.findViewById(R.id.fileDate);
            fileSize = itemView.findViewById(R.id.fileSize);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        void updateUI () {
            File file = (File) itemView.getTag();
            fileSize.setText(StorageUtil.userFriendlyFileSize(file.length()));
            try {
                Date creationDate = new SimpleDateFormat(StorageUtil.FILE_NAME_DATE_PATTERN, Locale.getDefault())
                        .parse(
                            StorageUtil.parseDateStringFromBackupName(file.getName())
                        );
                fileDate.setText(fileDateFormat.format(creationDate));
            } catch (Exception ex) {
                try {
                    this.fileDate.setText(fileDateFormat.format(new Date(file.lastModified())));
                } catch (Exception ex2) {
                    fileDate.setText("????");
                }
            }
        }

        ImageButton getMenuButton() {
            return menuButton;
        }

    }
}
