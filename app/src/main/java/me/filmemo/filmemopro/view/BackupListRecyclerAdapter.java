package me.filmemo.filmemopro.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import me.filmemo.filmemopro.R;
import me.filmemo.filmemopro.util.StorageManager;

public class BackupListRecyclerAdapter extends RecyclerView.Adapter<BackupListRecyclerAdapter.BackupFileViewHolder>  {

    private List<DocumentFile> files;
    private final View.OnClickListener clickListener;
    private boolean useDateAsTitle = true;

    public BackupListRecyclerAdapter(List<DocumentFile> files, View.OnClickListener clickListener) {
        this.files = files;
        this.clickListener = clickListener;
    }

    public void setUseDateAsTitle(boolean useDateAsTitle) {
        this.useDateAsTitle = useDateAsTitle;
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
            DocumentFile tag = files.get(position);
            if(tag != null) {
                holder.getMenuButton().setTag(tag);
                holder.itemView.setTag(tag);
                holder.itemView.setOnClickListener(clickListener);
                holder.updateUI(useDateAsTitle);
            }
        }
    }

    @Override
    public int getItemCount() {
        return files != null ? files.size() : 0;
    }

    public void setList(List<DocumentFile> files) {
        this.files = files;
        notifyDataSetChanged();
    }

    static class BackupFileViewHolder extends RecyclerView.ViewHolder {

        private final SimpleDateFormat fileDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        private final TextView fileDate;
        private final TextView fileSize;
        private final ImageButton menuButton;

        BackupFileViewHolder(View itemView) {
            super(itemView);
            fileDate = itemView.findViewById(R.id.brand);
            fileSize = itemView.findViewById(R.id.type);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        void updateUI (boolean useDateAsTitle) {
            DocumentFile file = (DocumentFile) itemView.getTag();
            fileSize.setText(StorageManager.userFriendlyFileSize(file.length()));
            if(useDateAsTitle) {
                try {
                    Date creationDate = new SimpleDateFormat(StorageManager.FILE_NAME_DATE_PATTERN, Locale.getDefault())
                            .parse(
                                    StorageManager.parseDateStringFromBackupName(file.getName())
                            );
                    fileDate.setText(fileDateFormat.format(creationDate));
                } catch (Exception ex) {
                    try {
                        this.fileDate.setText(fileDateFormat.format(new Date(file.lastModified())));
                    } catch (Exception ex2) {
                        fileDate.setText("????");
                    }
                }
            } else {
                fileDate.setText(file.getName());
            }
        }

        ImageButton getMenuButton() {
            return menuButton;
        }

    }
}
