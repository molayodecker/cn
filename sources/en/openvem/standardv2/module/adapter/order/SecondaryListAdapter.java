package en.openvem.standardv2.module.adapter.order;

import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public abstract class SecondaryListAdapter<GVH, SVH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<Boolean> groupItemStatus = new ArrayList();
    private List<DataTree> dataTrees = new ArrayList();

    public abstract RecyclerView.ViewHolder groupItemViewHolder(ViewGroup parent);

    public abstract void onGroupItemBindViewHolder(RecyclerView.ViewHolder holder, int groupItemIndex);

    public abstract void onGroupItemClick(Boolean isExpand, GVH holder, int groupItemIndex);

    public abstract void onSubItemBindViewHolder(RecyclerView.ViewHolder holder, int groupItemIndex, int subItemIndex);

    public abstract void onSubItemClick(SVH holder, int groupItemIndex, int subItemIndex);

    public abstract RecyclerView.ViewHolder subItemViewHolder(ViewGroup parent);

    public void notifyNewData(List data) {
        setDataTrees(data);
    }

    private final void setDataTrees(List dt) {
        this.dataTrees = dt;
        initGroupItemStatus(this.groupItemStatus);
        notifyDataSetChanged();
    }

    private void initGroupItemStatus(List l) {
        for (int i = 0; i < this.dataTrees.size(); i++) {
            l.add(false);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == 0) {
            RecyclerView.ViewHolder viewHolder = groupItemViewHolder(parent);
            return viewHolder;
        }
        if (viewType != 1) {
            return null;
        }
        RecyclerView.ViewHolder viewHolder2 = subItemViewHolder(parent);
        return viewHolder2;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final void onBindViewHolder(final RecyclerView.ViewHolder holder, int position) {
        final ItemStatus itemStatus = getItemStatusByPosition(position);
        final DataTree dt = this.dataTrees.get(itemStatus.getGroupItemIndex());
        if (itemStatus.getViewType() == 0) {
            onGroupItemBindViewHolder(holder, itemStatus.getGroupItemIndex());
            holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.adapter.order.SecondaryListAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    int groupItemIndex = itemStatus.getGroupItemIndex();
                    if (((Boolean) SecondaryListAdapter.this.groupItemStatus.get(groupItemIndex)).booleanValue()) {
                        SecondaryListAdapter.this.onGroupItemClick(true, holder, groupItemIndex);
                        SecondaryListAdapter.this.groupItemStatus.set(groupItemIndex, false);
                        SecondaryListAdapter.this.notifyItemRangeRemoved(holder.getAdapterPosition() + 1, dt.getSubItems().size());
                    } else {
                        SecondaryListAdapter.this.onGroupItemClick(false, holder, groupItemIndex);
                        SecondaryListAdapter.this.groupItemStatus.set(groupItemIndex, true);
                        SecondaryListAdapter.this.notifyItemRangeInserted(holder.getAdapterPosition() + 1, dt.getSubItems().size());
                    }
                }
            });
        } else if (itemStatus.getViewType() == 1) {
            onSubItemBindViewHolder(holder, itemStatus.getGroupItemIndex(), itemStatus.getSubItemIndex());
            holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.adapter.order.SecondaryListAdapter.2
                /* JADX WARN: Multi-variable type inference failed */
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    SecondaryListAdapter.this.onSubItemClick(holder, itemStatus.getGroupItemIndex(), itemStatus.getSubItemIndex());
                }
            });
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final int getItemCount() {
        int itemCount = 0;
        if (this.groupItemStatus.size() == 0) {
            return 0;
        }
        for (int i = 0; i < this.dataTrees.size(); i++) {
            if (this.groupItemStatus.get(i).booleanValue()) {
                itemCount += this.dataTrees.get(i).getSubItems().size() + 1;
            } else {
                itemCount++;
            }
        }
        return itemCount;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final int getItemViewType(int position) {
        return getItemStatusByPosition(position).getViewType();
    }

    private ItemStatus getItemStatusByPosition(int position) {
        ItemStatus itemStatus = new ItemStatus();
        int count = 0;
        int i = 0;
        while (true) {
            if (i >= this.groupItemStatus.size()) {
                break;
            }
            if (count == position) {
                itemStatus.setViewType(0);
                itemStatus.setGroupItemIndex(i);
                break;
            }
            if (count > position) {
                itemStatus.setViewType(1);
                itemStatus.setGroupItemIndex(i - 1);
                itemStatus.setSubItemIndex(position - (count - this.dataTrees.get(i - 1).getSubItems().size()));
                break;
            }
            count++;
            if (this.groupItemStatus.get(i).booleanValue()) {
                count += this.dataTrees.get(i).getSubItems().size();
            }
            i++;
        }
        if (i >= this.groupItemStatus.size()) {
            itemStatus.setGroupItemIndex(i - 1);
            itemStatus.setViewType(1);
            itemStatus.setSubItemIndex(position - (count - this.dataTrees.get(i - 1).getSubItems().size()));
        }
        return itemStatus;
    }

    private static class ItemStatus {
        public static final int VIEW_TYPE_GROUPITEM = 0;
        public static final int VIEW_TYPE_SUBITEM = 1;
        private int groupItemIndex = 0;
        private int subItemIndex = -1;
        private int viewType;

        public int getViewType() {
            return this.viewType;
        }

        public void setViewType(int viewType) {
            this.viewType = viewType;
        }

        public int getGroupItemIndex() {
            return this.groupItemIndex;
        }

        public void setGroupItemIndex(int groupItemIndex) {
            this.groupItemIndex = groupItemIndex;
        }

        public int getSubItemIndex() {
            return this.subItemIndex;
        }

        public void setSubItemIndex(int subItemIndex) {
            this.subItemIndex = subItemIndex;
        }
    }

    public static final class DataTree<K, V> {
        private K groupItem;
        private List<V> subItems;

        public DataTree(K groupItem, List<V> subItems) {
            this.groupItem = groupItem;
            this.subItems = subItems;
        }

        public K getGroupItem() {
            return this.groupItem;
        }

        public List<V> getSubItems() {
            return this.subItems;
        }
    }
}
