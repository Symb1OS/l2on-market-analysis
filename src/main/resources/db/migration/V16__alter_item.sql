use market_analysis;

alter table L2_ITEM
	add GRADE varchar(5);

alter table L2_ITEM
	add CRYSTAL bigint;

alter table L2_ITEM
	add SHOP bigint;